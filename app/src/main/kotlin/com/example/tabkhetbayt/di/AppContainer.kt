package com.example.tabkhetbayt.di

import android.content.Context
import com.example.tabkhetbayt.data.api.ApiClient
import com.example.tabkhetbayt.data.local.SessionStore
import com.example.tabkhetbayt.data.repository.TabkhetBaytRepository
import com.example.tabkhetbayt.data.repository.FakeTabkhetBaytRepository
import com.example.tabkhetbayt.data.repository.RemoteTabkhetBaytRepository

enum class BackendMode(val label: String) {
  FAKE("FakeRepository (بيانات تجريبية محلية)"),
  REST_API("Retrofit REST API (سيرفر المشروع)"),
}

object AppContainer {

  const val USE_REAL_API: Boolean = true

  const val API_BASE_URL: String = ApiClient.DEFAULT_BASE_URL

  var repository: TabkhetBaytRepository = FakeTabkhetBaytRepository()
    private set

  var activeMode: BackendMode = BackendMode.FAKE
    private set

  fun init(context: Context) {
    if (USE_REAL_API) {
      val sessionStore = SessionStore(context.applicationContext)
      repository = RemoteTabkhetBaytRepository(
        sessionStore = sessionStore,
        baseUrl = API_BASE_URL,
      )
      activeMode = BackendMode.REST_API
    } else {
      repository = FakeTabkhetBaytRepository()
      activeMode = BackendMode.FAKE
    }
  }
}
