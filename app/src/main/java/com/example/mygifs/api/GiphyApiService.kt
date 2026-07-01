package com.example.mygifs.api

import com.example.mygifs.data.DataClass
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface GiphyApiService {
    @GET("v1/gifs/trending")
    suspend fun getTrendingGifs(
        @Query("api_key") apiKey: String,
        @Query("limit") limit: Int,
        @Query("offset") offset: Int = 0
    ): Response<DataClass.GiphyResponse>

    @GET("v1/gifs/search")
    suspend fun searchGifs(
        @Query("api_key") apiKey: String,
        @Query("q") query: String,
        @Query("limit") limit: Int ,
        @Query("offset") offset: Int = 0
    ): Response<DataClass.GiphyResponse>

}

