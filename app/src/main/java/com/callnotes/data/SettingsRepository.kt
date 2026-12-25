package com.callnotes.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.ByteBuffer
import java.security.KeyStore
import java.util.Calendar
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class AppSettings(
    val openRouterEndpoint: String,
    val openRouterModel: String,
    val groqEndpoint: String,
    val dailyRequestLimit: Int,
    val recordingsTreeUri: String?
)

class SettingsRepository(context: Context) {
    private val preferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun getSettings(): AppSettings = AppSettings(
        openRouterEndpoint = preferences.getString(KEY_OPENROUTER_ENDPOINT, DEFAULT_OPENROUTER_ENDPOINT)
            ?: DEFAULT_OPENROUTER_ENDPOINT,
        openRouterModel = preferences.getString(KEY_OPENROUTER_MODEL, DEFAULT_OPENROUTER_MODEL)
            ?: DEFAULT_OPENROUTER_MODEL,
        groqEndpoint = preferences.getString(KEY_GROQ_ENDPOINT, DEFAULT_GROQ_ENDPOINT)
            ?: DEFAULT_GROQ_ENDPOINT,
        dailyRequestLimit = preferences.getInt(KEY_DAILY_REQUEST_LIMIT, DEFAULT_DAILY_REQUEST_LIMIT),
        recordingsTreeUri = preferences.getString(KEY_RECORDINGS_TREE_URI, null)
    )

    fun getOpenRouterApiKey(): String? = getSecret(KEY_OPENROUTER_API_KEY)

    fun getGroqApiKey(): String? = getSecret(KEY_GROQ_API_KEY)

    fun getDailyRequestCount(): Int {
        val now = Calendar.getInstance()
        val sameDay = preferences.getInt(KEY_USAGE_YEAR, -1) == now.get(Calendar.YEAR) &&
            preferences.getInt(KEY_USAGE_DAY, -1) == now.get(Calendar.DAY_OF_YEAR)
        return if (sameDay) preferences.getInt(KEY_USAGE_COUNT, 0) else 0
    }

    @Synchronized
    fun saveSettings(
        openRouterApiKey: String?,
        openRouterEndpoint: String,
        openRouterModel: String,
        groqApiKey: String?,
        dailyRequestLimit: Int,
        recordingsTreeUri: String?
    ) {
        requireHttpsEndpoint(openRouterEndpoint)
        require(dailyRequestLimit > 0) { "O limite diário de requisições deve ser maior que zero." }
        require(openRouterModel.isNotBlank()) { "Informe o modelo do OpenRouter." }

        val editor = preferences.edit()
            .putString(KEY_OPENROUTER_ENDPOINT, openRouterEndpoint.trim())
            .putString(KEY_OPENROUTER_MODEL, openRouterModel.trim())
            .putString(KEY_GROQ_ENDPOINT, DEFAULT_GROQ_ENDPOINT)
            .putInt(KEY_DAILY_REQUEST_LIMIT, dailyRequestLimit)
        if (!recordingsTreeUri.isNullOrBlank()) {
            editor.putString(KEY_RECORDINGS_TREE_URI, recordingsTreeUri)
        }
        if (!openRouterApiKey.isNullOrBlank()) {
            editor.putString(KEY_OPENROUTER_API_KEY, encrypt(openRouterApiKey.trim()))
        }
        if (!groqApiKey.isNullOrBlank()) {
            editor.putString(KEY_GROQ_API_KEY, encrypt(groqApiKey.trim()))
        }
        check(editor.commit()) { "Não foi possível salvar as configurações." }
    }

    fun setRecordingsTreeUri(uri: String) {
        check(preferences.edit().putString(KEY_RECORDINGS_TREE_URI, uri).commit()) {
            "Não foi possível salvar a pasta de gravações."
        }
    }

    fun consumeDailyRequest(): Boolean {
        synchronized(USAGE_LOCK) {
            val now = Calendar.getInstance()
            val today = now.get(Calendar.DAY_OF_YEAR)
            val year = now.get(Calendar.YEAR)
            val storedYear = preferences.getInt(KEY_USAGE_YEAR, -1)
            val storedDay = preferences.getInt(KEY_USAGE_DAY, -1)
            val count = if (storedYear == year && storedDay == today) {
                preferences.getInt(KEY_USAGE_COUNT, 0)
            } else {
                0
            }
            if (count >= getSettings().dailyRequestLimit) return false
            check(
                preferences.edit()
                    .putInt(KEY_USAGE_YEAR, year)
                    .putInt(KEY_USAGE_DAY, today)
                    .putInt(KEY_USAGE_COUNT, count + 1)
                    .commit()
            ) { "Não foi possível atualizar o contador local de requisições." }
            return true
        }
    }

    private fun getSecret(key: String): String? =
        preferences.getString(key, null)?.let(::decrypt)

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        val payload = ByteBuffer.allocate(cipher.iv.size + encrypted.size)
            .put(cipher.iv)
            .put(encrypted)
            .array()
        return Base64.encodeToString(payload, Base64.NO_WRAP)
    }

    private fun decrypt(value: String): String {
        val payload = Base64.decode(value, Base64.NO_WRAP)
        require(payload.size > GCM_IV_LENGTH_BYTES) { "Valor criptografado inválido." }
        val buffer = ByteBuffer.wrap(payload)
        val iv = ByteArray(GCM_IV_LENGTH_BYTES)
        buffer.get(iv)
        val encrypted = ByteArray(buffer.remaining())
        buffer.get(encrypted)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
        return String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private fun requireHttpsEndpoint(endpoint: String) {
        val scheme = runCatching { java.net.URI(endpoint.trim()).scheme }.getOrNull()
        require(scheme.equals("https", ignoreCase = true)) {
            "O endpoint do OpenRouter deve usar HTTPS."
        }
    }

    companion object {
        private const val PREFERENCES_NAME = "secure_settings"
        private const val ANDROID_KEY_STORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "callnotes_api_keys_v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_IV_LENGTH_BYTES = 12
        private const val GCM_TAG_LENGTH_BITS = 128

        private const val KEY_OPENROUTER_API_KEY = "openrouter_api_key"
        private const val KEY_GROQ_API_KEY = "groq_api_key"
        private const val KEY_OPENROUTER_ENDPOINT = "openrouter_endpoint"
        private const val KEY_OPENROUTER_MODEL = "openrouter_model"
        private const val KEY_GROQ_ENDPOINT = "groq_endpoint"
        private const val KEY_DAILY_REQUEST_LIMIT = "daily_request_limit"
        private const val KEY_RECORDINGS_TREE_URI = "recordings_tree_uri"
        private const val KEY_USAGE_YEAR = "usage_year"
        private const val KEY_USAGE_DAY = "usage_day"
        private const val KEY_USAGE_COUNT = "usage_count"

        const val DEFAULT_OPENROUTER_ENDPOINT =
            "https://openrouter.ai/api/v1/chat/completions"
        const val DEFAULT_OPENROUTER_MODEL = "openai/gpt-4o-mini"
        const val DEFAULT_GROQ_ENDPOINT =
            "https://api.groq.com/openai/v1/audio/transcriptions"
        const val DEFAULT_DAILY_REQUEST_LIMIT = 40
        private val USAGE_LOCK = Any()
    }
}
