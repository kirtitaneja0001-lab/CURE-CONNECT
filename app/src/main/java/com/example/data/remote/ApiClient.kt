package com.example.data.remote

import com.squareup.moshi.Moshi
import java.util.concurrent.TimeUnit
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object ApiClient {

  /**
   * @param baseUrl must end with "/".
   * @param bearerToken optional; sent as `Authorization: Bearer ...` when not blank.
   * @param debugLogging logs request lines/headers only (never bodies: they contain health data).
   */
  fun create(
    baseUrl: String,
    bearerToken: String = "",
    debugLogging: Boolean = false,
  ): CureConnectApi {
    val client =
      OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .apply {
          if (bearerToken.isNotBlank()) {
            addInterceptor(
              Interceptor { chain ->
                chain.proceed(
                  chain.request().newBuilder().header("Authorization", "Bearer $bearerToken").build()
                )
              }
            )
          }
          if (debugLogging) {
            addInterceptor(
              HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
                redactHeader("Authorization")
              }
            )
          }
        }
        .build()

    return Retrofit.Builder()
      .baseUrl(baseUrl)
      .client(client)
      .addConverterFactory(MoshiConverterFactory.create(Moshi.Builder().build()))
      .build()
      .create(CureConnectApi::class.java)
  }
}
