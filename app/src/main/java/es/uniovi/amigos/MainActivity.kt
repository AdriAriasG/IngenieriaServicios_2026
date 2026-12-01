package es.uniovi.amigos

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.preference.PreferenceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class MainActivity : AppCompatActivity() {
    private var map: MapView? = null // referencia al mapa

    // obtengo el viewmodel, es el mismo aunque gire la pantalla
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // cargo la interfaz
        setContentView(R.layout.activity_main)

        // leo la configuracion en otro hilo porque accede a disco
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                val ctx: Context = applicationContext
                Configuration.getInstance()
                    .load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx))
            }
            // ya con la configuracion, inicializo el mapa
            map = findViewById(R.id.map)
            map?.setTileSource(TileSourceFactory.MAPNIK)
            centrarMapaEnEuropa()
            // si la lista llego antes que el mapa, la pinto ahora
            viewModel.amigosList.value?.let { paintAmigosList(it) }
        }

        // cada vez que cambia la lista de amigos, los pinto
        viewModel.amigosList.observe(this) { listaDeAmigos ->
            Log.d("MainActivity", "¡Observer notificado! Amigos: $listaDeAmigos")
            paintAmigosList(listaDeAmigos)
        }
    }

    override fun onResume() {
        super.onResume()
        map?.onResume()
    }

    override fun onPause() {
        super.onPause()
        map?.onPause()
    }

    // centro el mapa en paris con un zoom que muestre europa
    fun centrarMapaEnEuropa() {
        val mapController = map?.controller
        mapController?.setZoom(5.5)
        val startPoint = GeoPoint(48.8583, 2.2944)
        mapController?.setCenter(startPoint)
    }

    // pongo una chincheta en el mapa
    private fun addMarker(latitud: Double, longitud: Double, name: String?) {
        // si el mapa aun es nulo no hago nada
        map?.let { mapaNoNulo ->
            val coords = GeoPoint(latitud, longitud)
            val startMarker = Marker(mapaNoNulo)
            startMarker.position = coords
            startMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            startMarker.title = name
            mapaNoNulo.overlays.add(startMarker)
        }
    }

    // pinto todos los amigos de la lista
    private fun paintAmigosList(amigos: List<Amigo>) {
        // primero borro las chinchetas de antes
        map?.overlays?.clear()
        for (amigo in amigos) {
            addMarker(amigo.lati, amigo.longi, amigo.name)
        }
        // obligo al mapa a repintarse
        map?.invalidate()
    }
}
