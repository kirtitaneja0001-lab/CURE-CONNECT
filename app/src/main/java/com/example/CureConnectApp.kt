package com.example

import android.app.Application
import com.example.data.CareRepository
import com.example.data.local.CureConnectDatabase
import com.example.data.remote.ApiClient

/** Manual dependency container: one Room database and one API client for the whole process. */
class AppContainer(application: Application) {
  val repository: CareRepository by lazy {
    CareRepository(
      db = CureConnectDatabase.build(application),
      api =
        ApiClient.create(
          baseUrl = BuildConfig.API_BASE_URL,
          bearerToken = BuildConfig.API_TOKEN,
          debugLogging = BuildConfig.DEBUG,
        ),
    )
  }
}

class CureConnectApp : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
  }
}
