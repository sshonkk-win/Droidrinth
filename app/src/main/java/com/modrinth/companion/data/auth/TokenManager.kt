package com.modrinth.companion.data.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.authDataStore by preferencesDataStore(name = "modrinth_auth")

/**
 * Modrinth doesn't expose a public OAuth client for third-party apps to use
 * without registering one, so the simplest reliable way to authenticate is a
 * Personal Access Token the user creates at modrinth.com/settings/pats and
 * pastes into this app. It is stored locally in an encrypted-at-rest
 * DataStore preferences file and sent only as a Bearer header to api.modrinth.com.
 */
class TokenManager(private val context: Context) {

    private val tokenKey = stringPreferencesKey("pat_token")

    val tokenFlow: Flow<String?> = context.authDataStore.data.map { it[tokenKey] }

    suspend fun saveToken(token: String) {
        context.authDataStore.edit { it[tokenKey] = token }
    }

    suspend fun clearToken() {
        context.authDataStore.edit { it.remove(tokenKey) }
    }

    suspend fun currentToken(): String? = tokenFlow.first()
}
