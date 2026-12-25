package com.callnotes.worker

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.callnotes.ai.CallAiClient
import com.callnotes.data.CallNotesDatabase
import com.callnotes.data.CallRecordEntity
import com.callnotes.data.CallStatus
import com.callnotes.data.DemandEntity
import com.callnotes.data.SettingsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import java.security.MessageDigest
import java.util.Locale

class CallScanWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    private val dao = CallNotesDatabase.getInstance(appContext).callDao()
    private val settingsRepository = SettingsRepository(appContext)
    private val aiClient = CallAiClient(appContext.contentResolver, settingsRepository)

    override suspend fun doWork(): Result = SCAN_MUTEX.withLock {
        scanOnce()
    }

    private suspend fun scanOnce(): Result {
        val treeUri = settingsRepository.getSettings().recordingsTreeUri
            ?.let(Uri::parse)
            ?: return Result.failure()
        val tree = DocumentFile.fromTreeUri(applicationContext, treeUri)
            ?: return Result.failure()
        if (!tree.isDirectory || !tree.canRead()) return Result.failure()

        return try {
            scanDirectory(tree)
            Result.success()
        } catch (error: SecurityException) {
            Log.e(TAG, "Acesso à pasta de gravações revogado.", error)
            Result.failure()
        } catch (error: IOException) {
            Log.e(TAG, "Falha ao varrer a pasta de gravações.", error)
            Result.retry()
        }
    }

    private suspend fun scanDirectory(directory: DocumentFile) {
        for (file in directory.listFiles()) {
            if (file.isDirectory) {
                scanDirectory(file)
            } else if (file.isFile && isAudioFile(file)) {
                processFile(file)
            }
        }
    }

    private suspend fun processFile(file: DocumentFile) {
        val uri = file.uri
        val sourceUri = uri.toString()
        val initialSize = file.length()
        val initialModifiedAt = file.lastModified()
        val fileName = file.name ?: uri.lastPathSegment ?: "recording"
        val recordedAt = initialModifiedAt.takeIf { it > 0L } ?: System.currentTimeMillis()
        val existingCall = dao.findCallBySource(sourceUri)
        if (existingCall == null) {
            dao.insertCall(
                CallRecordEntity(
                    sourceUri = sourceUri,
                    fileName = fileName,
                    fileSize = initialSize,
                    modifiedAt = initialModifiedAt,
                    recordedAt = recordedAt,
                    phoneNumber = extractPhoneNumber(fileName)
                )
            )
        } else {
            val changed =
                existingCall.fileSize != initialSize || existingCall.modifiedAt != initialModifiedAt
            dao.updateFileMetadata(
                id = existingCall.id,
                fileName = fileName,
                fileSize = initialSize,
                modifiedAt = initialModifiedAt,
                recordedAt = recordedAt,
                phoneNumber = extractPhoneNumber(fileName) ?: existingCall.phoneNumber
            )
            if (changed) {
                dao.deleteDemandForCall(existingCall.id)
                dao.updateProcessing(existingCall.id, CallStatus.DISCOVERED)
            }
        }
        val call = dao.findCallBySource(sourceUri)
            ?: throw IOException("Não foi possível registrar o arquivo $fileName.")

        if (call.status in TERMINAL_STATUSES &&
            call.fileSize == initialSize &&
            call.modifiedAt == initialModifiedAt
        ) {
            return
        }
        if (initialSize <= 0L) {
            dao.updateProcessing(
                call.id,
                status = CallStatus.WAITING_FOR_STABILITY,
                errorMessage = "O arquivo ainda está vazio."
            )
            return
        }

        dao.updateProcessing(call.id, CallStatus.WAITING_FOR_STABILITY)
        delay(STABILITY_CHECK_DELAY_MS)
        val latest = DocumentFile.fromSingleUri(applicationContext, uri)
            ?: throw IOException("Não foi possível verificar novamente $fileName.")
        val latestSize = latest.length()
        val latestModifiedAt = latest.lastModified()
        if (!latest.exists() || latestSize != initialSize || latestModifiedAt != initialModifiedAt) {
            dao.updateProcessing(
                call.id,
                status = CallStatus.WAITING_FOR_STABILITY,
                errorMessage = "A gravação ainda está sendo escrita; será verificada novamente."
            )
            return
        }

        try {
            val contentHash = sha256(uri)
            val duplicate = dao.findCompletedByHash(contentHash)
            if (duplicate != null && duplicate.id != call.id) {
                dao.updateProcessing(
                    call.id,
                    status = CallStatus.DISCARDED,
                    errorMessage = "Arquivo duplicado da ligação ${duplicate.id}.",
                    processedAt = System.currentTimeMillis()
                )
                dao.upsertDemand(
                    DemandEntity(
                        callRecordId = call.id,
                        scheduled = false,
                        discarded = true,
                        customerName = null,
                        phoneNumber = call.phoneNumber,
                        serviceDate = null,
                        serviceTime = null,
                        demand = null,
                        summary = null,
                        discardReason = "Arquivo de áudio duplicado.",
                        createdAt = System.currentTimeMillis()
                    )
                )
                return
            }

            val durationMs = getDurationMs(uri)
            if (durationMs < MIN_DURATION_MS) {
                dao.updateProcessing(
                    call.id,
                    status = CallStatus.FILTERED_SHORT,
                    durationMs = durationMs,
                    errorMessage = "Duração abaixo do mínimo de 10 segundos.",
                    processedAt = System.currentTimeMillis()
                )
                return
            }

            val settings = settingsRepository.getSettings()
            val groqKey = settingsRepository.getGroqApiKey()
            val openRouterKey = settingsRepository.getOpenRouterApiKey()
            if (groqKey.isNullOrBlank() || openRouterKey.isNullOrBlank()) {
                throw IllegalStateException(
                    "Configure as chaves do Groq e do OpenRouter antes de sincronizar."
                )
            }
            dao.updateProcessing(call.id, CallStatus.TRANSCRIBING, durationMs)
            val transcript = aiClient.transcribe(uri, fileName, settings.groqEndpoint)
            dao.updateProcessing(
                call.id,
                status = CallStatus.CLASSIFYING,
                durationMs = durationMs,
                transcript = transcript
            )
            val result = aiClient.classify(
                transcript = transcript,
                recordedAt = call.recordedAt,
                phoneNumber = call.phoneNumber,
                settings = settings
            )
            val finalStatus = if (result.discarded) CallStatus.DISCARDED else CallStatus.COMPLETED
            dao.upsertDemand(
                DemandEntity(
                    callRecordId = call.id,
                    scheduled = result.scheduled,
                    discarded = result.discarded,
                    customerName = result.customerName,
                    phoneNumber = call.phoneNumber,
                    serviceDate = result.serviceDate,
                    serviceTime = result.serviceTime,
                    demand = result.demand,
                    summary = result.summary,
                    discardReason = result.discardReason,
                    createdAt = System.currentTimeMillis()
                )
            )
            dao.updateProcessing(
                call.id,
                status = finalStatus,
                durationMs = durationMs,
                transcript = transcript,
                processedAt = System.currentTimeMillis()
            )
            dao.updateContentHash(call.id, contentHash)
        } catch (error: Exception) {
            Log.e(TAG, "Falha ao processar gravação id=${call.id}.", error)
            dao.markFailed(
                call.id,
                status = CallStatus.FAILED,
                errorMessage = error.message ?: error.javaClass.simpleName,
                processedAt = System.currentTimeMillis()
            )
        }
    }

    private fun isAudioFile(file: DocumentFile): Boolean {
        val extension = file.name?.substringAfterLast('.', "")?.lowercase(Locale.ROOT)
        return extension in SUPPORTED_AUDIO_EXTENSIONS ||
            file.type?.startsWith("audio/") == true
    }

    private fun getDurationMs(uri: Uri): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(applicationContext, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?: throw IOException("Não foi possível ler a duração do áudio.")
        } catch (error: RuntimeException) {
            throw IOException("Formato de áudio não reconhecido: $uri", error)
        } finally {
            retriever.release()
        }
    }

    private fun sha256(uri: Uri): String {
        val input = applicationContext.contentResolver.openInputStream(uri)
            ?: throw IOException("Não foi possível ler o arquivo para deduplicação: $uri")
        val digest = MessageDigest.getInstance("SHA-256")
        input.use { stream ->
            val buffer = ByteArray(HASH_BUFFER_SIZE)
            while (true) {
                val count = stream.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { byte -> "%02x".format(byte) }
    }

    private fun extractPhoneNumber(fileName: String): String? {
        val candidates = PHONE_PATTERN.findAll(fileName).map { match ->
            match.value.trim()
        }
        return candidates.firstOrNull { candidate ->
            candidate.count(Char::isDigit) in MIN_PHONE_DIGITS..MAX_PHONE_DIGITS &&
                !DATE_PATTERN.matches(candidate)
        }?.let { candidate ->
            val digits = candidate.filter(Char::isDigit)
            if (candidate.trimStart().startsWith("+")) "+$digits" else digits
        }
    }

    companion object {
        const val PERIODIC_WORK_NAME = "call-recordings-periodic-scan"
        const val MANUAL_WORK_NAME = "call-recordings-manual-scan"
        private const val TAG = "CallScanWorker"
        private const val MIN_DURATION_MS = 10_000L
        private const val STABILITY_CHECK_DELAY_MS = 5_000L
        private const val HASH_BUFFER_SIZE = 64 * 1024
        private const val MIN_PHONE_DIGITS = 8
        private const val MAX_PHONE_DIGITS = 15
        private val SCAN_MUTEX = Mutex()
        private val SUPPORTED_AUDIO_EXTENSIONS =
            setOf("m4a", "mp3", "aac", "wav", "ogg", "opus", "flac", "3gp")
        private val PHONE_PATTERN = Regex("""(?<!\d)\+?\d[\d ()-]{7,}\d(?!\d)""")
        private val DATE_PATTERN = Regex("""\d{4}-\d{2}-\d{2}""")
        private val TERMINAL_STATUSES = setOf(
            CallStatus.FILTERED_SHORT,
            CallStatus.COMPLETED,
            CallStatus.DISCARDED
        )
    }
}
