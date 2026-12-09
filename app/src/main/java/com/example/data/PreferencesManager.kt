package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "cv_pro_prefs")

class PreferencesManager(private val context: Context) {

    companion object {
        val KEY_IS_PREMIUM = booleanPreferencesKey("is_premium")
        val KEY_IS_PRO = booleanPreferencesKey("is_pro")
        val KEY_EXPIRATION_TIMESTAMP = longPreferencesKey("expiration_timestamp")
        val KEY_GITHUB_REPO = stringPreferencesKey("github_repo")
    }

    val githubRepoFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_GITHUB_REPO].orEmpty()
    }

    val isPremiumFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        val isPrem = preferences[KEY_IS_PREMIUM] ?: false
        val expiry = preferences[KEY_EXPIRATION_TIMESTAMP] ?: 0L
        isPrem && (expiry == 0L || System.currentTimeMillis() < expiry)
    }

    val isProFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        val isPro = preferences[KEY_IS_PRO] ?: false
        val expiry = preferences[KEY_EXPIRATION_TIMESTAMP] ?: 0L
        isPro && (expiry == 0L || System.currentTimeMillis() < expiry)
    }

    val remainingDaysFlow: Flow<Int> = context.dataStore.data.map { preferences ->
        val expiry = preferences[KEY_EXPIRATION_TIMESTAMP] ?: 0L
        if (expiry > System.currentTimeMillis()) {
            val diffMs = expiry - System.currentTimeMillis()
            val days = (diffMs / (1000L * 60 * 60 * 24)).toInt() + 1
            days.coerceAtLeast(1)
        } else {
            0
        }
    }

    val expirationDateStringFlow: Flow<String> = context.dataStore.data.map { preferences ->
        val expiry = preferences[KEY_EXPIRATION_TIMESTAMP] ?: 0L
        if (expiry > 0L) {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            sdf.format(Date(expiry))
        } else {
            ""
        }
    }

    suspend fun setSubscription(isPro: Boolean, durationDays: Int = 30) {
        val expiryMs = System.currentTimeMillis() + (durationDays.toLong() * 24L * 60L * 60L * 1000L)
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_PREMIUM] = true
            preferences[KEY_IS_PRO] = isPro
            preferences[KEY_EXPIRATION_TIMESTAMP] = expiryMs
        }
    }

    suspend fun setPremium(isPremium: Boolean, isPro: Boolean) {
        setSubscription(isPro = isPro, durationDays = 30)
    }

    suspend fun setGithubRepo(repo: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_GITHUB_REPO] = repo.trim()
        }
    }

    suspend fun getSubscriptionSnapshot(): Triple<Boolean, Boolean, Long> {
        val prefs = context.dataStore.data.first()
        val isPrem = prefs[KEY_IS_PREMIUM] ?: false
        val isPro = prefs[KEY_IS_PRO] ?: false
        val expiry = prefs[KEY_EXPIRATION_TIMESTAMP] ?: 0L
        return Triple(isPrem, isPro, expiry)
    }

    suspend fun restoreSubscription(isPremium: Boolean, isPro: Boolean, expirationTimestamp: Long) {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_PREMIUM] = isPremium
            preferences[KEY_IS_PRO] = isPro
            preferences[KEY_EXPIRATION_TIMESTAMP] = expirationTimestamp
        }
    }

    suspend fun resetStatus() {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_PREMIUM] = false
            preferences[KEY_IS_PRO] = false
            preferences[KEY_EXPIRATION_TIMESTAMP] = 0L
        }
    }
}
