package com.example.tabkhetbayt

import android.app.Application
import com.example.tabkhetbayt.di.AppContainer

class TabkhetBaytApp : Application() {
  override fun onCreate() {
    super.onCreate()
    AppContainer.init(this)
  }
}
