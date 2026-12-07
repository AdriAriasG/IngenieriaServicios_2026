package es.uniovi.amigos

import android.content.Intent
import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {
    // se llama cuando llega un mensaje de firebase
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d("FCM", "Mensaje recibido!")
        // aviso a la activity de que hay cambios en el servidor
        val intent = Intent("updateFromServer")
        // lo dirijo a mi propia app, desde android 14 si no no llega
        intent.setPackage(packageName)
        sendBroadcast(intent)
    }

    // se llama cuando firebase me da un token nuevo
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "Nuevo token generado: $token")
    }
}
