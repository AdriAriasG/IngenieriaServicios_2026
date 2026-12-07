package es.uniovi.amigos

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainViewModel(application: Application) : AndroidViewModel(application) {
    // avisos del gps
    private val locationFlow = application.createLocationFlow()
    private var escuchandoGps: Boolean = false // para no escuchar dos veces

    // datos del usuario, al principio no los tengo
    private var userName: String? = null
    var userId: Int? = null

    // privada, solo la cambia el viewmodel
    private val _amigosList = MutableLiveData<List<Amigo>>()
    // publica, la activity solo la observa
    val amigosList: LiveData<List<Amigo>> = _amigosList

    init {
        Log.d("MainViewModel", "MainViewModel created")
        startPolling() // empiezo el polling
    }

    // pido los amigos cada 5 segundos
    private fun startPolling() {
        viewModelScope.launch {
            while (true) {
                Log.d("Polling", "Timer disparado, pidiendo amigos...")
                getAmigosList()
                delay(5000)
            }
        }
    }

    // pido la lista de amigos al servidor
    fun getAmigosList() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getAmigos()
                // compruebo que la respuesta es buena
                if (!response.isSuccessful) {
                    Log.e("MainViewModel", "Error al pedir los amigos: ${response.code()}")
                    return@launch
                }
                val lista = response.body()
                if (lista == null) {
                    Log.e("MainViewModel", "La lista de amigos es nula")
                    return@launch
                }
                // publico la lista, esto avisa a la activity
                _amigosList.setValue(lista)
                Log.d("MainViewModel", "Amigos: ${amigosList.value}")
            } catch (e: Exception) {
                // por ejemplo, si el servidor esta parado
                Log.e("MainViewModel", "Excepción al pedir los amigos", e)
            }
        }
    }

    // guardo el nombre y busco su id en el servidor
    fun setUserName(name: String) {
        userName = name
        Log.d("MainViewModel", "Nombre de usuario establecido: $userName")

        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.getAmigoByName(name)
                val amigo = response.body()
                // si el nombre no existe el servidor devuelve 404
                if (!response.isSuccessful || amigo == null) {
                    Log.e("MainViewModel", "No encuentro a $name: ${response.code()}")
                    return@launch
                }
                userId = amigo.id

                // ya tengo el id, pido el token del dispositivo a firebase
                val token = FirebaseMessaging.getInstance().token.await()
                Log.d("MainViewModel", "Usuario: $userName, Id: $userId, Token: $token")

                // guardo el token en el servidor para que me pueda avisar
                val respuestaToken = RetrofitClient.api.updateAmigoDeviceToken(
                    amigo.id,
                    DeviceTokenPayload(token)
                )
                Log.d("MainViewModel", "Token enviado: ${respuestaToken.code()}")
            } catch (e: Exception) {
                Log.e("MainViewModel", "Excepción al buscar a $name", e)
            }
        }
    }

    // escucho el gps y mando cada posicion al servidor
    fun startLocationUpdates() {
        // al girar la pantalla me llaman otra vez, pero ya estoy escuchando
        if (escuchandoGps) return
        escuchandoGps = true

        viewModelScope.launch {
            locationFlow.collect { result ->
                // me llega un resultado nuevo del gps
                if (result is LocationResult.NewLocation) {
                    val location = result.location
                    Log.d("GPS", "Nueva ubicación: ${location.latitude}, ${location.longitude}")
                    // solo la mando si ya tengo el id del usuario
                    userId?.let { idNoNulo ->
                        try {
                            // el servidor guarda las coordenadas como texto
                            val payload = LocationPayload(
                                location.latitude.toString(),
                                location.longitude.toString()
                            )
                            val response = RetrofitClient.api.updateAmigoPosition(idNoNulo, payload)
                            Log.d("GPS", "Posición enviada: ${response.code()}")
                        } catch (e: Exception) {
                            Log.e("GPS", "Excepción al enviar la posición", e)
                        }
                    }
                } else if (result is LocationResult.ProviderDisabled) {
                    Log.w("GPS", "El proveedor de GPS está desactivado.")
                } else if (result is LocationResult.PermissionDenied) {
                    Log.e("GPS", "Permiso de ubicación denegado.")
                }
            }
        }
    }
}
