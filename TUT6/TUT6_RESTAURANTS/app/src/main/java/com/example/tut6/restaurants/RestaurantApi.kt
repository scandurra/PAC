package com.example.tut6.restaurants

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/** Le API del server Tutorato5_Restaurant: Retrofit genera il client HTTP da questa interfaccia. */
interface RestaurantApi {
    @GET("restaurants")
    suspend fun getRestaurants(): List<Restaurant>

    @GET("restaurants/{id}")
    suspend fun getRestaurant(@Path("id") id: Long): Restaurant

    // Il server legge name e location con @RequestParam: qui si mandano come form.
    @FormUrlEncoded
    @POST("restaurants")
    suspend fun addRestaurant(
        @Field("name") name: String,
        @Field("location") location: String
    ): Restaurant
}

object Network {
    // 10.0.2.2 = il PC visto dall'emulatore
    private const val BASE_URL = "http://10.0.2.2:8080/"

    private val json = Json { ignoreUnknownKeys = true }

    val api: RestaurantApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(
            json.asConverterFactory("application/json".toMediaType())
        )
        .build()
        .create(RestaurantApi::class.java)
}
