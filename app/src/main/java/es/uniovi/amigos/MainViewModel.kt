package es.uniovi.amigos

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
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
}
