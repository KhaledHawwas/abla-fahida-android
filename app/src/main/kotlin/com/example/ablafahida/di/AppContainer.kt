package com.example.ablafahida.di

import android.content.Context
import com.example.ablafahida.data.api.ApiClient
import com.example.ablafahida.data.local.SessionStore
import com.example.ablafahida.data.repository.AblaFahidaRepository
import com.example.ablafahida.data.repository.FakeAblaFahidaRepository
import com.example.ablafahida.data.repository.RemoteAblaFahidaRepository

enum class BackendMode(val label: String) {
  FAKE("FakeRepository (بيانات تجريبية محلية)"),
  REST_API("Retrofit REST API (سيرفر المشروع)"),
}

/**
 * حاوية حقن الاعتماديات (Dependency Container).
 *
 * للتبديل بين البيانات التجريبية والـ Real API:
 * غيّر الثابت [USE_REAL_API] من `false` إلى `true` وضع رابط السيرفر في [API_BASE_URL].
 */
object AppContainer {

  // =========================================================================
  // 🔄 Switch between Fake Data and Real REST API (change this one constant)
  //    false = FakeAblaFahidaRepository (works offline with sample data)
  //    true  = RemoteAblaFahidaRepository (Retrofit REST API)
  // =========================================================================
  const val USE_REAL_API: Boolean = false

  // Backend base URL used when USE_REAL_API = true (10.0.2.2 = PC localhost on emulator)
  const val API_BASE_URL: String = ApiClient.DEFAULT_BASE_URL

  var repository: AblaFahidaRepository = FakeAblaFahidaRepository()
    private set

  var activeMode: BackendMode = BackendMode.FAKE
    private set

  fun init(context: Context) {
    if (USE_REAL_API) {
      val sessionStore = SessionStore(context.applicationContext)
      repository = RemoteAblaFahidaRepository(
        sessionStore = sessionStore,
        baseUrl = API_BASE_URL,
      )
      activeMode = BackendMode.REST_API
    } else {
      repository = FakeAblaFahidaRepository()
      activeMode = BackendMode.FAKE
    }
  }
}
