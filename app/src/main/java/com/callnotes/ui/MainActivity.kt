package com.callnotes.ui

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.callnotes.data.CallNotesDatabase
import com.callnotes.data.CallWithDemand
import com.callnotes.data.SettingsRepository
import com.callnotes.ui.UiStyle.withMargins
import com.callnotes.worker.CallScanWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    private lateinit var content: LinearLayout
    private lateinit var history: LinearLayout
    private lateinit var todayCount: TextView
    private lateinit var appointmentCount: TextView

    private val folderPicker =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) saveRecordingsFolder(result.data)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UiStyle.applyWindowStyle(this)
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
            Toast.makeText(
                this,
                "Não foi possível manter o acesso à pasta: ${error.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun renderShell() {
        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(UiStyle.background)
        }
        content = UiStyle.run { column(20) }
        scrollView.addView(content)
        setContentView(scrollView)

        content.addView(
            UiStyle.run { text("CALLNOTES  ·  ASSISTENTE DE CAMPO", 12f, primary, bold = true) }
                .withMargins(top = 8, bottom = 12)
        )

        val hero = UiStyle.run {
            column(22).apply {
                gravity = Gravity.CENTER
                background = rounded(primarySoft, radius = 24)
                addView(text("Suas ligações,\norganizadas.", 28f, text, bold = true)
                    .withMargins(bottom = 10))
                addView(text(
                    "Acompanhe atendimentos, agendamentos e próximos passos em um só lugar.",
                    15f,
                    secondaryText
                ))
            }
        }
        content.addView(hero.withMargins(bottom = 4))

        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        stats.addView(
            statCard("HOJE", "0", "ligações", true),
            LinearLayout.LayoutParams(0, UiStyle.run { dp(108) }, 1f).apply {
                marginEnd = UiStyle.run { dp(6) }
            }
        )
        stats.addView(
            statCard("AGENDADOS", "0", "atendimentos", false),
            LinearLayout.LayoutParams(0, UiStyle.run { dp(108) }, 1f).apply {
                marginStart = UiStyle.run { dp(6) }
            }
        )
        content.addView(stats)

        content.addView(
            UiStyle.run { text("Ações rápidas", 18f, text, bold = true) }
                .withMargins(top = 4, bottom = -10)
        )
        content.addView(UiStyle.run {
            button("Sincronizar agora", primaryButton = true, action = ::syncNow)
        }.withMargins(bottom = 8))
        content.addView(UiStyle.run {
            button("Escolher pasta de gravações", action = ::chooseRecordingsFolder)
        }.withMargins(bottom = 8))
        content.addView(UiStyle.run {
            button("Configurações", outlined = true) {
                startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
            }
        })

        content.addView(
            UiStyle.run { text("Últimas ligações", 20f, text, bold = true) }
                .withMargins(top = 12, bottom = -8)
        )
        history = UiStyle.run { column() }
        content.addView(history.withMargins())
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
        history.removeAllViews()
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val start = today.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        todayCount.text = calls.count { it.call.recordedAt in start until end }.toString()
        appointmentCount.text = calls.count {
            it.demand?.scheduled == true && it.demand.discarded.not()
        }.toString()

        if (calls.isEmpty()) {
            val empty = UiStyle.run {
                column(22).apply {
                    gravity = Gravity.CENTER
                    background = rounded(surface, 22, border)
                    addView(text("Tudo tranquilo por aqui", 17f, text, bold = true))
                    addView(text(
                        "Suas ligações processadas vão aparecer aqui.",
                        14f,
                        secondaryText
                    ).withMargins(top = 8))
                }
            }
            history.addView(empty.withMargins(bottom = 12))
        } else {
            calls.forEach(::addCallRow)
        }
    }

    private fun addCallRow(item: CallWithDemand) {
        val call = item.call
        val demand = item.demand
        val card = UiStyle.run {
            column(18).apply {
                gravity = Gravity.CENTER
                background = rounded(surface, 22, border)
            }
        }
        card.addView(UiStyle.run { text(formatDate(call.recordedAt), 13f, secondaryText) })
        card.addView(UiStyle.run {
            text(
                demand?.customerName ?: demand?.demand ?: call.fileName,
                18f,
                text,
                bold = true
            )
        }.withMargins(top = 8))

        demand?.serviceDate?.let { date ->
            val appointment = listOfNotNull(date, demand.serviceTime).joinToString(" · ")
            card.addView(UiStyle.run { text(appointment, 14f, primary, bold = true) }
                .withMargins(top = 6))
        }
        demand?.demand?.takeIf(String::isNotBlank)?.let { value ->
            card.addView(UiStyle.run { text(value, 15f, text) }.withMargins(top = 10))
        }
        demand?.summary?.takeIf(String::isNotBlank)?.let { value ->
            card.addView(UiStyle.run { text(value, 14f, secondaryText) }.withMargins(top = 6))
        }
        demand?.discardReason?.let { value ->
            card.addView(UiStyle.run { text("Motivo do descarte: $value", 13f, danger) }
                .withMargins(top = 8))
        }
        card.addView(UiStyle.run {
            text("Telefone  ·  ${call.phoneNumber ?: "não identificado"}", 13f, secondaryText)
        }.withMargins(top = 8))

        val status = statusLabel(call.status)
        card.addView(UiStyle.run {
            text(status.first, 12f, status.second, bold = true).apply {
                setPadding(dp(12), dp(7), dp(12), dp(7))
                background = rounded(status.third, 20)
            }
        }.withMargins(width = ViewGroup.LayoutParams.WRAP_CONTENT, top = 12))
        call.errorMessage?.let { message ->
            card.addView(UiStyle.run { text(message, 13f, danger) }.withMargins(top = 8))
        }
        card.addView(UiStyle.run {
            button("Editar telefone") { editPhoneNumber(call.id, call.phoneNumber) }
        }.withMargins(top = 12))
        history.addView(card.withMargins(bottom = 12))
    }

    private fun statCard(label: String, value: String, caption: String, first: Boolean): LinearLayout {
        val card = UiStyle.run {
            column(14).apply {
                gravity = Gravity.CENTER
                background = rounded(surface, 20, border)
            }
        }
        if (first) todayCount = UiStyle.run { text(value, 25f, primary, bold = true) }
        else appointmentCount = UiStyle.run { text(value, 25f, primary, bold = true) }
        card.addView(UiStyle.run { text(label, 10f, secondaryText, bold = true) })
        card.addView((if (first) todayCount else appointmentCount).withMargins(top = 5))
        card.addView(UiStyle.run { text(caption, 12f, secondaryText) }.withMargins(top = 2))
        return card
    }

    private fun syncNow() {
        if (SettingsRepository(this).getSettings().recordingsTreeUri.isNullOrBlank()) {
            Toast.makeText(
                this,
                "Escolha a pasta de gravações antes de sincronizar.",
                Toast.LENGTH_LONG
            ).show()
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
            gravity = Gravity.CENTER
            setPadding(UiStyle.run { dp(16) }, UiStyle.run { dp(12) },
                UiStyle.run { dp(16) }, UiStyle.run { dp(12) })
            background = UiStyle.run { rounded(background, 14, border) }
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

    private fun formatDate(epochMs: Long): String =
        DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm")
            .withZone(ZoneId.systemDefault())
            .format(Instant.ofEpochMilli(epochMs))

    private fun statusLabel(status: String): Triple<String, Int, Int> = when (status) {
        "DISCOVERED" -> Triple("Encontrada", UiStyle.warning, UiStyle.warningSoft)
        "WAITING_FOR_STABILITY" -> Triple("Aguardando gravação", UiStyle.warning, UiStyle.warningSoft)
        "FILTERED_SHORT" -> Triple("Menos de 10 segundos", UiStyle.danger, UiStyle.dangerSoft)
        "TRANSCRIBING" -> Triple("Transcrevendo", UiStyle.primary, UiStyle.primarySoft)
        "CLASSIFYING" -> Triple("Analisando", UiStyle.primary, UiStyle.primarySoft)
        "COMPLETED" -> Triple("Processada", UiStyle.success, UiStyle.successSoft)
        "DISCARDED" -> Triple("Descartada", UiStyle.secondaryText, UiStyle.background)
        "FAILED" -> Triple("Falha · tente sincronizar", UiStyle.danger, UiStyle.dangerSoft)
        else -> Triple(status, UiStyle.secondaryText, UiStyle.background)
    }
}
