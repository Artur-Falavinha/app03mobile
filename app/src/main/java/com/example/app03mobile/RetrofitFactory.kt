package com.example.app03mobile

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitFactory {
    val awesomeApi: AwesomeApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://economia.awesomeapi.com.br/json/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AwesomeApi::class.java)
    }
}
