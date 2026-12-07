package es.uniovi.amigos

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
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

    // recibe los avisos que manda el servicio de firebase
    private val updateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            // compruebo que es el aviso que me interesa
            if (intent?.action == "updateFromServer") {
                Log.d("MainActivity", "¡Aviso de FCM recibido! hay que actualizar amigos...")
                // pido otra vez la lista de amigos
                viewModel.getAmigosList()
            }
        }
    }

    // dialogo que pide los permisos al usuario
    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            // esto se ejecuta cuando el usuario responde
            if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
                Log.d("Permissions", "Permiso de GPS CONCEDIDO")
                viewModel.startLocationUpdates()
            } else {
                Log.d("Permissions", "Permiso de GPS DENEGADO")
            }
        }

    // miro si tengo los permisos y si no los pido
    private fun checkAndRequestLocationPermissions() {
        val permissionsToRequest = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (permissionsToRequest.all {
                ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
            }) {
            Log.d("Permissions", "Permisos ya concedidos. Iniciando GPS.")
            viewModel.startLocationUpdates()
        } else {
            Log.d("Permissions", "No tenemos permisos. Solicitándolos...")
            requestPermissionLauncher.launch(permissionsToRequest)
        }
    }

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

        // pido los permisos del gps
        checkAndRequestLocationPermissions()

        // pregunto el nombre, si ya lo se (he girado la pantalla) no
        if (viewModel.userId == null) {
            askUserName()
        }
    }

    override fun onResume() {
        super.onResume()
        map?.onResume()

        // mientras estoy en primer plano escucho los avisos
        Log.d("MainActivity", "Registrando el receptor de avisos...")
        val filter = IntentFilter("updateFromServer")
        registerReceiver(updateReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
    }

    override fun onPause() {
        super.onPause()
        map?.onPause()

        // al pasar a segundo plano dejo de escucharlos
        Log.d("MainActivity", "Desregistrando el receptor de avisos...")
        unregisterReceiver(updateReceiver)
    }

    // pregunto el nombre al usuario con un dialogo
    private fun askUserName() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Identificación")
        builder.setMessage("Introduce tu nombre de usuario:")

        // campo para escribir el nombre
        val input = EditText(this)
        builder.setView(input)

        builder.setPositiveButton("Aceptar") { dialog, which ->
            val name = input.text.toString()
            // si ha escrito algo se lo paso al viewmodel
            if (name.isNotBlank()) {
                viewModel.setUserName(name)
            }
        }
        builder.show()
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
