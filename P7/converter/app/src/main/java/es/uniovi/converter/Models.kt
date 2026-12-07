package es.uniovi.converter

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// parte del json donde viene el cambio
data class Rates(
    val USD: Double
)

// json completo que devuelve el servicio
data class ExchangeRateResponse(
    val amount: Double,
    val base: String,
    val date: String,
    val rates: Rates
)

// api del servicio de cambio, solo uso GET /latest
interface ExchangeRateApi {
    @GET("latest")
    suspend fun convert(
        @Query("from") from: String,
        @Query("to") to: String,
        @Query("amount") amount: Double
    ): Response<ExchangeRateResponse>
}

// cliente de retrofit, solo hay uno en toda la app
object RetrofitClient {
    private const val BASE_URL = "https://api.frankfurter.app/"

    // creo retrofit la primera vez que se usa, con gson para leer el json
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // objeto con el que hago las llamadas
    val api: ExchangeRateApi by lazy {
        retrofit.create(ExchangeRateApi::class.java)
    }
}
