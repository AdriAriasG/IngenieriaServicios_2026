package es.uniovi.converter

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    // guardo aqui el cambio para no perderlo al girar la pantalla
    var euroToDollar: Double = 1.16
    var yaDescargado: Boolean = false // para no descargarlo varias veces

    // se ejecuta una sola vez, al crear el viewmodel
    init {
        Log.d("MainViewModel", "ViewModel created! Fetching data...")
    }

    // pido el cambio actual al servicio
    fun fetchExchangeRate() {
        // si ya lo tengo no hago nada
        if (yaDescargado) return

        // lanzo la peticion en una corutina
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.convert("EUR", "USD", 1.0)
                val exchangeRateResponse = response.body()
                // compruebo que la respuesta es buena
                if (!response.isSuccessful || exchangeRateResponse == null) {
                    Log.e("MainViewModel", "Error al obtener el cambio: ${response.code()}")
                    return@launch
                }
                // guardo el cambio y apunto que ya esta descargado
                euroToDollar = exchangeRateResponse.rates.USD
                yaDescargado = true
                Log.d("MainViewModel", "Cambio actualizado: $euroToDollar")
            } catch (e: Exception) {
                // por ejemplo, si no hay internet
                Log.e("MainViewModel", "Excepción al obtener el cambio", e)
            }
        }
    }
}
