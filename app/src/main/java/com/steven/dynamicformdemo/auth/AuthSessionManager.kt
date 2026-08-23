package com.steven.dynamicformdemo.auth

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.steven.dynamicformdemo.data.LoginResponse
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object AuthSessionManager {

    private const val PREFS_NAME = "dynamic_form_auth_session"
    private const val LEGACY_KEY_TOKEN = "token"
    private const val KEY_ENCRYPTED_TOKEN = "token_encrypted_v1"
    private const val KEY_USERNAME = "username"
    private const val KEY_DISPLAY_NAME = "display_name"
    private const val KEY_ROLE = "role"
    private const val KEYSTORE_ALIAS = "signing_platform_android_auth_token_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"

    private lateinit var prefs: SharedPreferences

    var currentUser by mutableStateOf<AuthenticatedUser?>(null)
        private set

    fun initialize(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        migrateLegacyTokenIfNeeded()

        val token = getToken()
        val username = prefs.getString(KEY_USERNAME, null)
        val displayName = prefs.getString(KEY_DISPLAY_NAME, null)
        val role = prefs.getString(KEY_ROLE, null)

        currentUser =
            if (
                token.isNullOrBlank() ||
                username.isNullOrBlank() ||
                displayName.isNullOrBlank() ||
                role.isNullOrBlank()
            ) {
                null
            } else {
                AuthenticatedUser(
                    username = username,
                    displayName = displayName,
                    role = role
                )
            }
    }

    fun saveSession(response: LoginResponse) {
        val encryptedToken = encryptToken(response.token)

        prefs.edit()
            .putString(KEY_ENCRYPTED_TOKEN, encryptedToken)
            .remove(LEGACY_KEY_TOKEN)
            .putString(KEY_USERNAME, response.username)
            .putString(KEY_DISPLAY_NAME, response.displayName)
            .putString(KEY_ROLE, response.role)
            .apply()

        currentUser = AuthenticatedUser(
            username = response.username,
            displayName = response.displayName,
            role = response.role
        )
    }

    fun clearSession() {
        prefs.edit().clear().apply()
        currentUser = null
    }

    fun getToken(): String? {
        val encryptedValue = prefs.getString(KEY_ENCRYPTED_TOKEN, null)
            ?.takeIf { it.isNotBlank() }
            ?: return null

        return decryptToken(encryptedValue).also { token ->
            if (token == null) {
                // Fail closed if ciphertext can no longer be decrypted, for
                // example after an app-data restore to a different device.
                prefs.edit().remove(KEY_ENCRYPTED_TOKEN).apply()
            }
        }
    }

    fun isLoggedIn(): Boolean {
        return !getToken().isNullOrBlank() && currentUser != null
    }

    private fun migrateLegacyTokenIfNeeded() {
        if (!prefs.getString(KEY_ENCRYPTED_TOKEN, null).isNullOrBlank()) {
            prefs.edit().remove(LEGACY_KEY_TOKEN).apply()
            return
        }

        val legacyToken = prefs.getString(LEGACY_KEY_TOKEN, null)
            ?.takeIf { it.isNotBlank() }
            ?: return

        val encrypted = runCatching { encryptToken(legacyToken) }.getOrNull()
        val editor = prefs.edit().remove(LEGACY_KEY_TOKEN)
        if (encrypted != null) {
            editor.putString(KEY_ENCRYPTED_TOKEN, encrypted)
        }
        editor.apply()
    }

    private fun encryptToken(token: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val encrypted = cipher.doFinal(token.toByteArray(Charsets.UTF_8))

        val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        val ciphertext = Base64.encodeToString(encrypted, Base64.NO_WRAP)
        return "$iv.$ciphertext"
    }

    private fun decryptToken(storedValue: String): String? = runCatching {
        val parts = storedValue.split('.', limit = 2)
        require(parts.size == 2)

        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val ciphertext = Base64.decode(parts[1], Base64.NO_WRAP)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getOrCreateSecretKey(),
            GCMParameterSpec(128, iv)
        )
        String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }.getOrNull()

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existingKey = keyStore.getKey(KEYSTORE_ALIAS, null) as? SecretKey
        if (existingKey != null) return existingKey

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )
        val keySpec = KeyGenParameterSpec.Builder(
            KEYSTORE_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()

        keyGenerator.init(keySpec)
        return keyGenerator.generateKey()
    }
}
