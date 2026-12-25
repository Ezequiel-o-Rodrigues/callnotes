package com.callnotes.ui

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.callnotes.data.CallNotesDatabase
import com.callnotes.data.CallWithDemand
import com.callnotes.data.SettingsRepository
import com.callnotes.worker.CallScanWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.collect
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    private lateinit var content: LinearLayout
    private val folderPicker =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) saveRecordingsFolder(result.data)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderShell()
        observeCalls()
    }

    private fun saveRecordingsFolder(data: Intent?) {
        val uri: Uri = data?.data ?: return
        val grantedFlags = data.flags and
            (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        try {
            contentResolver.takePersistableUriPermission(uri, grantedFlags)
            SettingsRepository(this).setRecordingsTreeUri(uri.toString())
            Toast.makeText(this, "Pasta de gravações salva.", Toast.LENGTH_SHORT).show()
        } catch (error: SecurityException) {
            Toast.makeText(this, "Não foi possível manter o acesso à pasta: ${error.message}", Toast.LENGTH_LONG)
                .show()
        }
    }

    private fun renderShell() {
        val scrollView = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }
        scrollView.addView(content)
        setContentView(scrollView)

        content.addView(TextView(this).apply {
            text = "Demandas de ligações"
            textSize = 24f
        })
        content.addView(TextView(this).apply {
            text = "As gravações são lidas da pasta escolhida. O processamento requer internet e suas chaves de API."
            textSize = 14f
            setPadding(0, 8, 0, 16)
        })
        content.addView(actionButton("Sincronizar agora", ::syncNow))
        content.addView(actionButton("Escolher pasta de gravações", ::chooseRecordingsFolder))
        content.addView(actionButton("Configurações e chaves de API") {
            startActivity(Intent(this, SettingsActivity::class.java))
        })
        content.addView(TextView(this).apply {
            text = "Histórico"
            textSize = 20f
            setPadding(0, 24, 0, 12)
        })
    }

    private fun observeCalls() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                CallNotesDatabase.getInstance(this@MainActivity)
                    .callDao()
                    .observeCallsWithDemands()
                    .collect(::renderCalls)
            }
        }
    }

    private fun renderCalls(calls: List<CallWithDemand>) {
        while (content.childCount > HISTORY_HEADER_INDEX + 1) {
            content.removeViewAt(content.childCount - 1)
        }
        if (calls.isEmpty()) {
            content.addView(TextView(this).apply {
                text = "Nenhuma ligação encontrada. Escolha a pasta de gravações e toque em Sincronizar agora."
            })
        } else {
            calls.forEach(::addCallRow)
        }
    }

    private fun addCallRow(item: CallWithDemand) {
        val call = item.call
        val demand = item.demand
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 12, 16, 12)
            setBackgroundColor(0xFFF1F3F4.toInt())
        }
        val details = listOfNotNull(
            formatDate(call.recordedAt),
            demand?.customerName,
            demand?.serviceDate?.let { date ->
                listOfNotNull(date, demand.serviceTime).joinToString(" ")
            },
            demand?.demand,
            demand?.summary,
            demand?.discardReason?.let { "Descarte: $it" },
            "Telefone: ${call.phoneNumber ?: "não identificado"}",
            "Status: ${statusLabel(call.status)}",
            call.errorMessage?.let { "Erro: $it" }
        )
        card.addView(TextView(this).apply {
            text = details.joinToString("\n")
            textSize = 15f
        })
        card.addView(actionButton("Editar telefone") {
            editPhoneNumber(call.id, call.phoneNumber)
        })
        content.addView(card, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = 12
        })
    }

    private fun syncNow() {
        if (SettingsRepository(this).getSettings().recordingsTreeUri.isNullOrBlank()) {
            Toast.makeText(this, "Escolha a pasta de gravações antes de sincronizar.", Toast.LENGTH_LONG)
                .show()
            return
        }
        val request = OneTimeWorkRequestBuilder<CallScanWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()
        WorkManager.getInstance(this).enqueueUniqueWork(
            CallScanWorker.MANUAL_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            request
        )
        Toast.makeText(this, "Sincronização adicionada à fila.", Toast.LENGTH_SHORT).show()
    }

    private fun chooseRecordingsFolder() {
        folderPicker.launch(Intent(Intent.ACTION_OPEN_DOCUMENT_TREE))
    }

    private fun editPhoneNumber(callId: Long, currentNumber: String?) {
        val input = EditText(this).apply {
            hint = "Telefone (opcional)"
            setText(currentNumber.orEmpty())
            inputType = android.text.InputType.TYPE_CLASS_PHONE
        }
        AlertDialog.Builder(this)
            .setTitle("Editar telefone")
            .setView(input)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Salvar") { _, _ ->
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        val dao = CallNotesDatabase.getInstance(this@MainActivity).callDao()
                        val number = input.text.toString().trim().ifEmpty { null }
                        dao.updatePhoneNumber(callId, number)
                        dao.updateDemandPhoneNumber(callId, number)
                    }
                }
            }
            .show()
    }

    private fun actionButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            gravity = Gravity.CENTER
            setOnClickListener { action() }
        }

    private fun formatDate(epochMs: Long): String =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            .withZone(ZoneId.systemDefault())
            .format(Instant.ofEpochMilli(epochMs))

    private fun statusLabel(status: String): String = when (status) {
        "DISCOVERED" -> "Encontrada"
        "WAITING_FOR_STABILITY" -> "Aguardando fim da gravação"
        "FILTERED_SHORT" -> "Descartada: menos de 10 segundos"
        "TRANSCRIBING" -> "Transcrevendo"
        "CLASSIFYING" -> "Analisando"
        "COMPLETED" -> "Processada"
        "DISCARDED" -> "Descartada"
        "FAILED" -> "Falha (tente sincronizar novamente)"
        else -> status
    }

    companion object {
        private const val HISTORY_HEADER_INDEX = 5
    }
}
