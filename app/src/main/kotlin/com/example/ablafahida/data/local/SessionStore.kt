package com.example.ablafahida.data.local

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ablafahida.data.model.UserRole
import com.example.ablafahida.data.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "tabkhet_bayt_session",
)

/**
 * يحفظ التوكن والدور (Customer / Chef) محلياً باستخدام Jetpack DataStore.
 */
class SessionStore(private val context: Context) {

  val sessionFlow: Flow<UserSession?> = context.sessionDataStore.data.map { prefs ->
    val token = prefs[KEY_TOKEN] ?: return@map null
    val roleStr = prefs[KEY_ROLE] ?: UserRole.CUSTOMER.apiValue
    UserSession(
      token = token,
      userId = prefs[KEY_USER_ID].orEmpty(),
      name = prefs[KEY_NAME].orEmpty(),
      phone = prefs[KEY_PHONE].orEmpty(),
      role = UserRole.fromApi(roleStr),
    )
  }

  suspend fun saveSession(session: UserSession) {
    context.sessionDataStore.edit { prefs ->
      prefs[KEY_TOKEN] = session.token
      prefs[KEY_USER_ID] = session.userId
      prefs[KEY_NAME] = session.name
      prefs[KEY_PHONE] = session.phone
      prefs[KEY_ROLE] = session.role.apiValue
    }
  }

  suspend fun clearSession() {
    context.sessionDataStore.edit { it.clear() }
  }

  companion object {
    private val KEY_TOKEN = stringPreferencesKey("auth_token")
    private val KEY_USER_ID = stringPreferencesKey("user_id")
    private val KEY_NAME = stringPreferencesKey("user_name")
    private val KEY_PHONE = stringPreferencesKey("user_phone")
    private val KEY_ROLE = stringPreferencesKey("user_role")
  }
}
