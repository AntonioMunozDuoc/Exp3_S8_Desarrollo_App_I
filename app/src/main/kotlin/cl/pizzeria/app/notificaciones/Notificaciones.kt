package cl.pizzeria.app.notificaciones

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import cl.pizzeria.app.R

// Canales y utilidades de notificación compartidos por el servicio y el broadcast receiver.
object Notificaciones {

    const val CANAL_CLIENTES = "pedidos_clientes"
    const val CANAL_SERVICIO = "servicio_segundo_plano"
    const val CANAL_SINCRONIZACION = "sincronizacion"

    // minSdk 26: los canales siempre existen, no hace falta revisar la versión.
    fun crearCanales(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CANAL_CLIENTES, "Avisos de pedidos", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Avisa al cliente cuando su pedido va en camino o ya llegó."
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(CANAL_SERVICIO, "Servicio en segundo plano", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Se muestra mientras la app envía avisos a los clientes."
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(CANAL_SINCRONIZACION, "Sincronización", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Resultado de la sincronización de pedidos al conectarse a Wi-Fi."
            }
        )
    }

    fun construir(
        context: Context,
        canal: String,
        titulo: String,
        texto: String,
        alTocar: PendingIntent? = null
    ): NotificationCompat.Builder = NotificationCompat.Builder(context, canal)
        .setSmallIcon(R.drawable.ic_notificacion)
        .setContentTitle(titulo)
        .setContentText(texto)
        .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
        .setContentIntent(alTocar)
        .setAutoCancel(true)

    // Android 13+ exige el permiso POST_NOTIFICATIONS; si el usuario no lo dio, simplemente no se muestra.
    fun publicar(context: Context, id: Int, notificacion: android.app.Notification) {
        val permitido = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (permitido) {
            NotificationManagerCompat.from(context).notify(id, notificacion)
        }
    }

    // PendingIntent que abre una actividad al tocar la notificación.
    fun abrir(context: Context, codigo: Int, intent: Intent): PendingIntent =
        PendingIntent.getActivity(context, codigo, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
}
