// file untuk menyimpan dan menghapus sesi login serta token JWT di DataStore (tanpa Room)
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

// inisialisasi file DataStore Preferences bernama "fleurista_session" di penyimpanan lokal HP
private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "fleurista_session")

// menampung status sesi login aktif (access token, refresh token, dan data user)
data class UserSession(
    val accessToken: String = "",
    val refreshToken: String = "",
    val user: User? = null
) {
    // bernilai true jika token tidak kosong dan data user tersedia
    val isLoggedIn: Boolean get() = accessToken.isNotBlank() && user != null
}

// pengelola penyimpanan sesi login berbasis DataStore Preferences
class SessionManager(private val context: Context) {

    // daftar nama kunci (key) yang disimpan di dalam DataStore
    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_ID = intPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_ROLE = stringPreferencesKey("user_role")
    }

    // memantau perubahan sesi secara reaktif (otomatis pindah Login <-> Katalog saat sesi berubah)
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

    // mengambil access token terbaru untuk ditempelkan ke header Authorization
    suspend fun getAccessToken(): String = sessionFlow.first().accessToken

    // mengambil refresh token terbaru untuk memperbarui access token saat expired
    suspend fun getRefreshToken(): String = sessionFlow.first().refreshToken

    // menyimpan pasangan token JWT dan data akun lengkap setelah login berhasil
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

    // mengganti token lama dengan token baru hasil auto-refresh
    suspend fun updateTokens(accessToken: String, refreshToken: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
        }
    }

    // memperbarui nama/no HP user di DataStore setelah edit profil
    suspend fun updateUser(user: User) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = user.name
            prefs[Keys.USER_PHONE] = user.phone
            prefs[Keys.USER_EMAIL] = user.email
            prefs[Keys.USER_ROLE] = user.role
        }
    }

    // menghapus seluruh data sesi dan token saat pengguna logout
    suspend fun clearSession() {
        context.sessionDataStore.edit { it.clear() }
    }
}
