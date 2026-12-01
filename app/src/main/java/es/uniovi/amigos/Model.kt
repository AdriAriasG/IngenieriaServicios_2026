package es.uniovi.amigos

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// datos de un amigo, con los mismos nombres que en el json
data class Amigo(
    val name: String,
    val lati: Double,
    val longi: Double
)

// api de mi servidor de amigos
interface AmigosApiService {
    // pido la lista de amigos
    @GET("api/amigos")
    suspend fun getAmigos(): Response<List<Amigo>>
}

// cliente de retrofit, solo hay uno en toda la app
object RetrofitClient {
    // url que me da ngrok, tiene que acabar en /
    private const val BASE_URL = "https://PENDIENTE.ngrok-free.app/"

    // creo retrofit la primera vez que se usa, con gson para leer el json
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // objeto con el que hago las llamadas
    val api: AmigosApiService by lazy {
        retrofit.create(AmigosApiService::class.java)
    }
}
