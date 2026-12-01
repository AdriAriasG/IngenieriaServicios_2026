package es.uniovi.amigos

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

// posibles resultados del gps, tambien los errores
sealed class LocationResult {
    data class NewLocation(val location: Location) : LocationResult()
    object PermissionDenied : LocationResult()
    object ProviderDisabled : LocationResult()
}

// convierto los avisos del gps en un flow
@SuppressLint("MissingPermission") // los permisos los pido en la activity
fun Context.createLocationFlow(): kotlinx.coroutines.flow.Flow<LocationResult> {
    val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

    // compruebo si el gps esta activado
    val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    if (!isGpsEnabled) {
        return kotlinx.coroutines.flow.flowOf(LocationResult.ProviderDisabled)
    }

    return callbackFlow {
        val locationListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                // mando la nueva posicion al flow
                trySend(LocationResult.NewLocation(location))
            }

            override fun onProviderDisabled(provider: String) {
                trySend(LocationResult.ProviderDisabled)
            }
        }

        // me avisa si me muevo mas de 10 metros y como mucho cada 5 segundos
        locationManager.requestLocationUpdates(
            LocationManager.GPS_PROVIDER,
            5000L,
            10f,
            locationListener
        )

        // cuando se cancela el flow dejo de escuchar
        awaitClose {
            locationManager.removeUpdates(locationListener)
        }
    }
}
