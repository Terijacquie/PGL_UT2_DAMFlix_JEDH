package com.example.pgl_ut2_damflix_fase2_jedh.Model.Remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private const val BASE_URL = "https://api.tvmaze.com/"

    val apiService: PeliculaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PeliculaApiService::class.java)
    }
}