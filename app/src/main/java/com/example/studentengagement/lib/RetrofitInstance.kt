package com.example.studentengagement.lib

import com.example.studentengagement.conf.ApiConf
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create

object RetrofitInstance {
    private const val BASE_URL = ApiConf.URL

    val retrofitService: Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    inline fun <reified T> createService(): T = retrofitService.create<T>()

}