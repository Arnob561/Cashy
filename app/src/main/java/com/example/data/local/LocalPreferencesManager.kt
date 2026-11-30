package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.cashyDataStore by preferencesDataStore(name = "cashy_local_prefs")

data class LocalSecurityPrefs(
    val pinEnabled: Boolean = false,
    val pinHash: String = "",
    val notificationsEnabled: Boolean = true
)

class LocalPreferencesManager(private val context: Context) {
    private object Keys {
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    }

    val prefsFlow: Flow<LocalSecurityPrefs> = context.cashyDataStore.data.map { prefs ->
        LocalSecurityPrefs(
            pinEnabled = prefs[Keys.PIN_ENABLED] ?: false,
            pinHash = prefs[Keys.PIN_HASH] ?: "",
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
        )
    }

    suspend fun setPin(pin: String?) {
        context.cashyDataStore.edit { prefs ->
            if (pin.isNullOrBlank()) {
                prefs[Keys.PIN_ENABLED] = false
                prefs[Keys.PIN_HASH] = ""
            } else {
                prefs[Keys.PIN_ENABLED] = true
                prefs[Keys.PIN_HASH] = hashPin(pin)
            }
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.cashyDataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    fun verifyPin(enteredPin: String, storedHash: String): Boolean {
        return hashPin(enteredPin) == storedHash
    }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest("cashy:$pin".toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
