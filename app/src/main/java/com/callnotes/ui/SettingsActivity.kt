package com.callnotes.ui

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.callnotes.data.SettingsRepository
import com.callnotes.ui.UiStyle.withMargins
import java.security.GeneralSecurityException

class SettingsActivity : Activity() {
    private lateinit var openRouterKey: EditText
    private lateinit var openRouterEndpoint: EditText
    private lateinit var openRouterModel: EditText
    private lateinit var groqKey: EditText
    private lateinit var dailyLimit: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UiStyle.applyWindowStyle(this)
        val repository = SettingsRepository(this)
        val settings = repository.getSettings()
        val root = UiStyle.run { column(20) }
        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(UiStyle.background)
            addView(root)
        }

        root.addView(UiStyle.run {
            button("‹  Voltar") { finish() }
        }.withMargins(bottom = 8))
        root.addView(UiStyle.run { text("Configurações", 28f, text, bold = true) })
        root.addView(UiStyle.run {
            text(
                "Ajuste suas conexões e o limite diário de uso.",
                14f,
                secondaryText
            )
        }.withMargins(top = 8, bottom = 8))

        val providerCard = UiStyle.run {
            column(18).apply {
                background = rounded(surface, 22, border)
                addView(text("Serviços de IA", 18f, text, bold = true))
                addView(text(
                    "Suas chaves ficam protegidas neste aparelho.",
                    13f,
                    secondaryText
                ).withMargins(top = 4, bottom = 4))
            }
        }
        openRouterKey = addField(
            providerCard,
            "Chave OpenRouter",
            "Vazia mantém a chave salva",
            password = true
        )
        openRouterEndpoint = addField(
            providerCard,
            "Endpoint OpenRouter",
            "https://openrouter.ai/api/v1/chat/completions"
        ).apply { setText(settings.openRouterEndpoint) }
        openRouterModel = addField(
            providerCard,
            "Modelo",
            "Ex.: openai/gpt-4o-mini"
        ).apply { setText(settings.openRouterModel) }
        groqKey = addField(
            providerCard,
            "Chave Groq",
            "Vazia mantém a chave salva",
            password = true
        )
        root.addView(providerCard)

        val usageCard = UiStyle.run {
            column(18).apply {
                background = rounded(surface, 22, border)
                addView(text("Limite de uso", 18f, text, bold = true))
                addView(text(
                    "Controle local de requisições por dia.",
                    13f,
                    secondaryText
                ).withMargins(top = 4))
            }
        }
        dailyLimit = addField(
            usageCard,
            "Requisições por dia",
            "Ex.: 40"
        ).apply {
            setText(settings.dailyRequestLimit.toString())
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        usageCard.addView(UiStyle.run {
            text(
                "Usadas hoje: ${repository.getDailyRequestCount()} requisições",
                13f,
                primary,
                bold = true
            )
        }.withMargins(top = 4))
        root.addView(usageCard)

        root.addView(UiStyle.run {
            button("Salvar configurações", primaryButton = true) {
                saveSettings(repository)
            }
        }.withMargins(top = 4, bottom = 12))

        root.addView(UiStyle.run {
            text(
                "O áudio e a transcrição são enviados aos provedores configurados.",
                12f,
                secondaryText
            )
        }.withMargins(bottom = 20))

        setContentView(scrollView, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ))
    }

    private fun addField(
        parent: LinearLayout,
        label: String,
        hintText: String,
        password: Boolean = false
    ): EditText {
        parent.addView(UiStyle.run { text(label, 13f, secondaryText, bold = true) }
            .withMargins(top = 8, bottom = 6))
        return EditText(this).apply {
            hint = hintText
            setSingleLine(true)
            textSize = 14f
            setTextColor(UiStyle.text)
            setHintTextColor(UiStyle.secondaryText)
            gravity = Gravity.CENTER
            textAlignment = View.TEXT_ALIGNMENT_CENTER
            minHeight = UiStyle.run { dp(52) }
            setPadding(
                UiStyle.run { dp(14) },
                UiStyle.run { dp(12) },
                UiStyle.run { dp(14) },
                UiStyle.run { dp(12) }
            )
            inputType = if (password) {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            } else {
                InputType.TYPE_CLASS_TEXT
            }
            background = UiStyle.run { rounded(background, 14, border) }
            parent.addView(
                this,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = UiStyle.run { dp(4) } }
            )
        }
    }

    private fun saveSettings(repository: SettingsRepository) {
        try {
            repository.saveSettings(
                openRouterApiKey = openRouterKey.text.toString(),
                openRouterEndpoint = openRouterEndpoint.text.toString(),
                openRouterModel = openRouterModel.text.toString(),
                groqApiKey = groqKey.text.toString(),
                dailyRequestLimit = dailyLimit.text.toString().toInt(),
                recordingsTreeUri = null
            )
            Toast.makeText(this, "Configurações salvas.", Toast.LENGTH_SHORT).show()
            finish()
        } catch (error: IllegalArgumentException) {
            Toast.makeText(this, error.message, Toast.LENGTH_LONG).show()
        } catch (error: IllegalStateException) {
            Toast.makeText(this, error.message, Toast.LENGTH_LONG).show()
        } catch (error: GeneralSecurityException) {
            Toast.makeText(
                this,
                "Não foi possível proteger as chaves neste dispositivo: ${error.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
