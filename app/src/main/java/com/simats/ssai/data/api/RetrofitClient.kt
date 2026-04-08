package com.simats.ssai.data.api

import android.content.Context
import com.simats.ssai.utils.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    const val BASE_URL = "http://172.20.10.5:5000/api/"
    private var retrofit: Retrofit? = null

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    fun getInstance(context: Context): ApiService {
        if (retrofit == null) {
            val sessionManager = SessionManager(context)
            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .addInterceptor(AuthInterceptor(sessionManager))
                .build()

            retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build()
        }
        return retrofit!!.create(ApiService::class.java)
    }
    
    // For cases where we need to refresh the client (e.g. after login)
    fun resetClient() {
        retrofit = null
    }
}
