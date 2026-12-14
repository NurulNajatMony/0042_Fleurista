package com.example.a0042_fleurista.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.a0042_fleurista.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "fleurista_session")

data class UserSession(
    val accessToken: String = "",
    val refreshToken: String = "",
    val user: User? = null
) {
    val isLoggedIn: Boolean get() = accessToken.isNotBlank() && user != null
}

class SessionManager(private val context: Context) {

    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_ID = intPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_ROLE = stringPreferencesKey("user_role")
    }

    val sessionFlow: Flow<UserSession> = context.sessionDataStore.data.map { prefs ->
        val access = prefs[Keys.ACCESS_TOKEN].orEmpty()
        val refresh = prefs[Keys.REFRESH_TOKEN].orEmpty()
        val userId = prefs[Keys.USER_ID]
        val user = if (userId != null) {
            User(
                id = userId,
                name = prefs[Keys.USER_NAME].orEmpty(),
                email = prefs[Keys.USER_EMAIL].orEmpty(),
                phone = prefs[Keys.USER_PHONE].orEmpty(),
                role = prefs[Keys.USER_ROLE].orEmpty()
            )
        } else {
            null
        }
        UserSession(accessToken = access, refreshToken = refresh, user = user)
    }

    suspend fun getAccessToken(): String = sessionFlow.first().accessToken

    suspend fun getRefreshToken(): String = sessionFlow.first().refreshToken

    suspend fun saveSession(accessToken: String, refreshToken: String, user: User) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
            prefs[Keys.USER_ID] = user.id
            prefs[Keys.USER_NAME] = user.name
            prefs[Keys.USER_EMAIL] = user.email
            prefs[Keys.USER_PHONE] = user.phone
            prefs[Keys.USER_ROLE] = user.role
        }
    }

    suspend fun updateTokens(accessToken: String, refreshToken: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun updateUser(user: User) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = user.name
            prefs[Keys.USER_PHONE] = user.phone
            prefs[Keys.USER_EMAIL] = user.email
            prefs[Keys.USER_ROLE] = user.role
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { it.clear() }
    }
}
