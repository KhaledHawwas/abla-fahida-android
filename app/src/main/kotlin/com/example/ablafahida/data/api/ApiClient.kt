package com.example.ablafahida.data.api

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * ينشئ Retrofit Client مع حقن التوكن (Bearer Token) تلقائياً في كل Request.
 */
object ApiClient {

  // Live backend server URL (https://tabkht-bayt.doasp.net/swagger)
  const val DEFAULT_BASE_URL = "https://tabkht-bayt.doasp.net/"

  fun create(
    baseUrl: String = DEFAULT_BASE_URL,
    tokenProvider: () -> String?,
  ): ApiService {
    val authInterceptor = Interceptor { chain ->
      val token = tokenProvider()
      val req = if (!token.isNullOrBlank()) {
        chain.request().newBuilder()
          .addHeader("Authorization", "Bearer $token")
          .build()
      } else {
        chain.request()
      }
      chain.proceed(req)
    }

    val logger = HttpLoggingInterceptor().apply {
      level = HttpLoggingInterceptor.Level.BODY
    }

    val client = OkHttpClient.Builder()
      .addInterceptor(authInterceptor)
      .addInterceptor(logger)
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(15, TimeUnit.SECONDS)
      .build()

    return Retrofit.Builder()
      .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
      .client(client)
      .addConverterFactory(GsonConverterFactory.create())
      .build()
      .create(ApiService::class.java)
  }
}
