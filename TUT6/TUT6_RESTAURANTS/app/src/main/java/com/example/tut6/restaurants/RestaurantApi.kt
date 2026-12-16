package com.example.tut6.restaurants

import java.lang.reflect.Type
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Converter
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Le API del server Tutorato5_Restaurant_Es3 (le stesse della collection Postman).
 * Retrofit genera il client HTTP da questa interfaccia.
 */
interface RestaurantApi {

    // ---------- Ristoranti

    @GET("restaurants")
    suspend fun getRestaurants(): List<Restaurant>

    @GET("restaurants/{id}")
    suspend fun getRestaurant(@Path("id") id: Long): Restaurant

    /** Nomi che iniziano con prefix (distingue maiuscole e minuscole). */
    @GET("restaurants/prefix/{prefix}")
    suspend fun getRestaurantsByPrefix(@Path("prefix") prefix: String): List<Restaurant>

    @POST("restaurants")
    suspend fun addRestaurant(
        @Query("name") name: String,
        @Query("location") location: String
    ): Restaurant

    /** 204 se cancellato, 404 se non c'era. */
    @DELETE("restaurants/{id}")
    suspend fun deleteRestaurant(@Path("id") id: Long): Response<Unit>

    // ---------- Menu
    // Se il menu non c'e' il server risponde 200 con corpo vuoto: body() vale null.

    @GET("menus/ID/{restaurantId}")
    suspend fun getMenuByRestaurantId(@Path("restaurantId") restaurantId: Long): Response<Menu>

    @GET("menus/name/{restaurantName}")
    suspend fun getMenuByRestaurantName(@Path("restaurantName") name: String): Response<Menu>

    @GET("menus/byid/{menuId}")
    suspend fun getMenuById(@Path("menuId") menuId: Long): Response<Menu>

    /*
     * Le due scritture seguenti sono GET perche' cosi' le espone il server.
     * In un'API REST ben fatta sarebbero POST con il corpo JSON.
     */

    /** Crea il menu: name e price sono ripetuti, uno per piatto e nello stesso ordine. */
    @GET("menus/addmenu/{restaurantId}")
    suspend fun createMenu(
        @Path("restaurantId") restaurantId: Long,
        @Query("name") names: List<String>,
        @Query("price") prices: List<Double>
    ): Response<Menu>

    /** Aggiunge un piatto a un menu che esiste gia'. */
    @GET("menus/addpiatto/{restaurantId}")
    suspend fun addDish(
        @Path("restaurantId") restaurantId: Long,
        @Query("name") name: String,
        @Query("price") price: Double
    ): Response<Menu>
}

/** Il corpo di una risposta 2xx (null se vuoto); per gli altri codici lancia HttpException. */
fun <T> Response<T>.bodyOrNull(): T? {
    if (!isSuccessful) throw HttpException(this)
    return body()
}

/** Un corpo vuoto non e' un JSON valido: lo si trasforma in null prima di decodificarlo. */
private object EmptyBodyAsNull : Converter.Factory() {
    override fun responseBodyConverter(
        type: Type,
        annotations: Array<out Annotation>,
        retrofit: Retrofit
    ): Converter<ResponseBody, Any?> {
        val next = retrofit.nextResponseBodyConverter<Any?>(this, type, annotations)
        return Converter { body ->
            if (body.source().exhausted()) null else next.convert(body)
        }
    }
}

object Network {
    // 10.0.2.2 = il PC visto dall'emulatore; porta e percorso sono quelli del server
    private const val BASE_URL = "http://10.0.2.2:8085/api/v1/"

    private val json = Json { ignoreUnknownKeys = true }

    fun create(client: OkHttpClient = OkHttpClient()): RestaurantApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        // L'ordine conta: prima il controllo del corpo vuoto, poi il JSON
        .addConverterFactory(EmptyBodyAsNull)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(RestaurantApi::class.java)

    val api: RestaurantApi by lazy { create() }
}
