package es.uniovi.converter

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    // cambio de euros a dolares, este valor es por si falla el servicio
    private var euroToDollar: Double = 1.16

    // los campos de texto, los inicializo en onCreate
    private lateinit var editTextEuros: EditText
    private lateinit var editTextDollars: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // cargo la interfaz
        setContentView(R.layout.activity_main)
        // dejo hueco para las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // busco los campos de texto por su id
        editTextEuros = findViewById(R.id.editTextEuros)
        editTextDollars = findViewById(R.id.editTextDollars)

        // pido el cambio al servicio
        fetchExchangeRate()
    }

    // pido el cambio actual en una corutina para no bloquear la interfaz
    private fun fetchExchangeRate() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.convert("EUR", "USD", 1.0)
                val exchangeRateResponse = response.body()
                // compruebo que la respuesta es buena
                if (!response.isSuccessful || exchangeRateResponse == null) {
                    Log.e("MainActivity", "Error al obtener el cambio: ${response.code()}")
                    return@launch
                }
                // guardo el cambio y aviso
                euroToDollar = exchangeRateResponse.rates.USD
                Toast.makeText(
                    this@MainActivity,
                    "Cambio actualizado: $euroToDollar",
                    Toast.LENGTH_SHORT
                ).show()
                Log.d("MainActivity", "Cambio actualizado: $euroToDollar")
            } catch (e: Exception) {
                // por ejemplo, si no hay internet
                Log.e("MainActivity", "Excepción al obtener el cambio", e)
            }
        }
    }

    // se llama al pulsar To Dollars
    fun onClickToDollars(view: View) {
        convert(editTextEuros, editTextDollars, euroToDollar)
    }

    // se llama al pulsar To Euros, uso el cambio inverso
    fun onClickToEuros(view: View) {
        convert(editTextDollars, editTextEuros, 1 / euroToDollar)
    }

    // leo el origen, multiplico por el factor y lo escribo en el destino
    private fun convert(source: EditText, destination: EditText, factor: Double) {
        val text = source.text.toString()
        val value = text.toDoubleOrNull()
        // si no es un numero, vacio el destino
        if (value == null) {
            destination.setText("")
            return
        }
        destination.setText((value * factor).toString())
    }
}
