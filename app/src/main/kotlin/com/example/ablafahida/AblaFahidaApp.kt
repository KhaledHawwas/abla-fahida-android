package com.example.ablafahida

import android.app.Application
import com.example.ablafahida.di.AppContainer

class AblaFahidaApp : Application() {
  override fun onCreate() {
    super.onCreate()
    AppContainer.init(this)
  }
}
