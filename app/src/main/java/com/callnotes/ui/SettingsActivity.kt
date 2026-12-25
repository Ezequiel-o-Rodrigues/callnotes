package com.callnotes.ui

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.callnotes.data.SettingsRepository
import java.security.GeneralSecurityException

class SettingsActivity : Activity() {
    private lateinit var openRouterKey: EditText
    private lateinit var openRouterEndpoint: EditText
    private lateinit var openRouterModel: EditText
    private lateinit var groqKey: EditText
    private lateinit var dailyLimit: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = SettingsRepository(this)
        val settings = repository.getSettings()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }
        val scrollView = ScrollView(this).apply { addView(root) }

        root.addView(TextView(this).apply {
            text = "Configurações"
            textSize = 24f
        })
        root.addView(TextView(this).apply {
            text = "Deixe uma chave vazia para manter a chave já salva. As chaves são criptografadas com uma chave do Android Keystore."
            setPadding(0, 8, 0, 12)
        })
        openRouterKey = addField(root, "API Key OpenRouter (vazia mantém a atual)", password = true)
        openRouterEndpoint = addField(root, "Endpoint OpenRouter").apply {
            setText(settings.openRouterEndpoint)
        }
        openRouterModel = addField(root, "Modelo OpenRouter").apply {
            setText(settings.openRouterModel)
        }
        groqKey = addField(root, "API Key Groq (vazia mantém a atual)", password = true)
        dailyLimit = addField(root, "Limite local de requisições por dia").apply {
            setText(settings.dailyRequestLimit.toString())
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        root.addView(TextView(this).apply {
            text = "Uso local hoje: ${repository.getDailyRequestCount()} requisições."
            setPadding(0, 8, 0, 8)
        })
        root.addView(Button(this).apply {
            text = "Salvar configurações"
            setOnClickListener {
                try {
                    repository.saveSettings(
                        openRouterApiKey = openRouterKey.text.toString(),
                        openRouterEndpoint = openRouterEndpoint.text.toString(),
                        openRouterModel = openRouterModel.text.toString(),
                        groqApiKey = groqKey.text.toString(),
                        dailyRequestLimit = dailyLimit.text.toString().toInt(),
                        recordingsTreeUri = null
                    )
                    Toast.makeText(this@SettingsActivity, "Configurações salvas.", Toast.LENGTH_SHORT).show()
                    finish()
                } catch (error: IllegalArgumentException) {
                    Toast.makeText(this@SettingsActivity, error.message, Toast.LENGTH_LONG).show()
                } catch (error: IllegalStateException) {
                    Toast.makeText(this@SettingsActivity, error.message, Toast.LENGTH_LONG).show()
                } catch (error: GeneralSecurityException) {
                    Toast.makeText(
                        this@SettingsActivity,
                        "Não foi possível proteger as chaves neste dispositivo: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        })
        setContentView(scrollView, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ))
    }

    private fun addField(parent: LinearLayout, label: String, password: Boolean = false): EditText {
        parent.addView(TextView(this).apply {
            text = label
            setPadding(0, 12, 0, 4)
        })
        return EditText(this).apply {
            hint = label
            if (password) {
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            parent.addView(
                this,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
    }
}
