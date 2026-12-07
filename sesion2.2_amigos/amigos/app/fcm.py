# envio de notificaciones fcm a los moviles de los amigos
import os
import firebase_admin
from firebase_admin import credentials, messaging

# el fichero de credenciales esta en la misma carpeta que este modulo
json_secrets = os.path.join(os.path.dirname(__file__), "serviceAccount.json")

# cargo las credenciales e inicializo firebase; si falla sigo sin notificaciones
try:
    cred = credentials.Certificate(json_secrets)
    firebase_admin.initialize_app(cred)
except Exception as e:
    print(f"Error al inicializar firebase: {e}")
    cred = None

def notificar_amigos(tokens, body):
    "mando la notificacion con ese cuerpo a todos los tokens de la lista"
    # sin tokens o sin credenciales no hago nada
    if not tokens or cred is None:
        print("No se envia la notificacion: no hay tokens o credenciales")
        return
    try:
        # el titulo da igual, lo importante es el cuerpo
        notification_payload = messaging.Notification(title="Amigos", body=body)
        message = messaging.MulticastMessage(
            notification=notification_payload,
            tokens=tokens
        )
        response = messaging.send_each_for_multicast(message)
        print(f"Notificacion '{body}' enviada: {response.success_count} ok, {response.failure_count} fallos")
    except Exception as e:
        print(f"Error al enviar la notificacion: {e}")
