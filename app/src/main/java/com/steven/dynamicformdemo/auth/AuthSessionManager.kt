package com.steven.dynamicformdemo.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.steven.dynamicformdemo.data.LoginResponse

object AuthSessionManager {

    private const val PREFS_NAME = "dynamic_form_auth_session"
    private const val KEY_TOKEN = "token"
    private const val KEY_USERNAME = "username"
    private const val KEY_DISPLAY_NAME = "display_name"
    private const val KEY_ROLE = "role"

    private lateinit var prefs: SharedPreferences

    var currentUser by mutableStateOf<AuthenticatedUser?>(null)
        private set

    fun initialize(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

        val token = prefs.getString(KEY_TOKEN, null)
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
        prefs.edit()
            .putString(KEY_TOKEN, response.token)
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
        return prefs.getString(KEY_TOKEN, null)
    }

    fun isLoggedIn(): Boolean {
        return !getToken().isNullOrBlank() && currentUser != null
    }
}