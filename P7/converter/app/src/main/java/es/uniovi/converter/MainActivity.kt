package es.uniovi.converter

import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    // obtengo el viewmodel, es el mismo aunque gire la pantalla
    private val viewModel: MainViewModel by viewModels()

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

        // le pido al viewmodel que descargue el cambio
        viewModel.fetchExchangeRate()
    }

    // se llama al pulsar To Dollars
    fun onClickToDollars(view: View) {
        val factor = viewModel.euroToDollar
        convert(editTextEuros, editTextDollars, factor)
    }

    // se llama al pulsar To Euros, uso el cambio inverso
    fun onClickToEuros(view: View) {
        val factor = 1 / viewModel.euroToDollar
        convert(editTextDollars, editTextEuros, factor)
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
