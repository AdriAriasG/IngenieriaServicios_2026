package es.uniovi.amigos

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

// datos de un amigo, con los mismos nombres que en el json
data class Amigo(
    val id: Int,
    val name: String,
    val lati: Double,
    val longi: Double
)

// lo que mando para cambiar la posicion
data class LocationPayload(
    val lati: String,
    val longi: String
)

// lo que mando para guardar el token del dispositivo
data class DeviceTokenPayload(
    val device: String
)

// api de mi servidor de amigos
interface AmigosApiService {
    // pido la lista de amigos
    @GET("api/amigos")
    suspend fun getAmigos(): Response<List<Amigo>>

    // busco un amigo por su nombre
    @GET("api/amigo/byName/{name}")
    suspend fun getAmigoByName(
        @Path("name") name: String
    ): Response<Amigo>

    // actualizo la posicion de un amigo
    @PUT("api/amigo/{id}")
    suspend fun updateAmigoPosition(
        @Path("id") amigoId: Int,
        @Body payload: LocationPayload
    ): Response<Amigo>

    // guardo el token del dispositivo de un amigo
    @PUT("api/amigo/{id}")
    suspend fun updateAmigoDeviceToken(
        @Path("id") amigoId: Int,
        @Body payload: DeviceTokenPayload
    ): Response<Amigo>
}

// cliente de retrofit, solo hay uno en toda la app
object RetrofitClient {
    // url que me da ngrok, tiene que acabar en /
    private const val BASE_URL = "https://cupped-stony-efficient.ngrok-free.dev/"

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
