package cl.pizzeria.app.receptor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.widget.Toast
import cl.pizzeria.app.Dependencias
import cl.pizzeria.app.MainActivity
import cl.pizzeria.app.notificaciones.Notificaciones
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Broadcast Receiver que sincroniza los pedidos cuando el dispositivo se conecta a una red Wi-Fi.
 *
 * Escucha dos acciones, ambas declaradas con un intent-filter en AndroidManifest.xml:
 * - [ACTION_WIFI_CONECTADO]: la envía [vigilarWifi] cada vez que el sistema avisa que hay una red Wi-Fi nueva.
 * - [ACTION_SINCRONIZAR]: la envía el botón "Sincronizar ahora" para probar el receiver sin depender de la red.
 */
class ConexionWifiReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_WIFI_CONECTADO -> sincronizar(context, motivo = "Wi-Fi conectado")
            ACTION_SINCRONIZAR -> sincronizar(context, motivo = "Sincronización manual")
        }
    }

    // goAsync() permite terminar el trabajo con corrutinas sin que Android cierre el receptor antes de tiempo.
    private fun sincronizar(context: Context, motivo: String) {
        val aplicacion = context.applicationContext
        Toast.makeText(aplicacion, "$motivo: sincronizando pedidos...", Toast.LENGTH_SHORT).show()

        val pendiente = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val cantidad = Dependencias.repositorio.sincronizar()
                val notificacion = Notificaciones.construir(
                    context = aplicacion,
                    canal = Notificaciones.CANAL_SINCRONIZACION,
                    titulo = motivo,
                    texto = "Se sincronizaron $cantidad pedido(s) con el servidor.",
                    alTocar = Notificaciones.abrir(aplicacion, 0, Intent(aplicacion, MainActivity::class.java))
                ).build()
                Notificaciones.publicar(aplicacion, ID_NOTIFICACION_SINCRONIZACION, notificacion)
            } finally {
                pendiente.finish()
            }
        }
    }

    companion object {
        const val ACTION_SINCRONIZAR = "cl.pizzeria.app.action.SINCRONIZAR"
        const val ACTION_WIFI_CONECTADO = "cl.pizzeria.app.action.WIFI_CONECTADO"
        private const val ID_NOTIFICACION_SINCRONIZACION = 9000

        /**
         * Le pide al sistema que avise cuando aparezca una red Wi-Fi con internet (la forma vigente de detectarlo:
         * el broadcast CONNECTIVITY_ACTION está obsoleto y ya no es fiable). Cada aviso se convierte en un
         * broadcast dirigido a esta app, que atiende el receiver. Se ignora la red que ya estaba conectada al
         * abrir la app: solo cuenta una conexión nueva.
         */
        fun vigilarWifi(context: Context) {
            val aplicacion = context.applicationContext
            val conectividad = aplicacion.getSystemService(ConnectivityManager::class.java)
            var ignorarRedActual = hayWifi(conectividad)

            val peticion = NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            conectividad.registerNetworkCallback(peticion, object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    if (ignorarRedActual) {
                        ignorarRedActual = false
                        return
                    }
                    enviar(aplicacion, ACTION_WIFI_CONECTADO)
                }
            })
        }

        // Dispara la sincronización a mano (botón "Sincronizar ahora").
        fun enviarSincronizacion(context: Context) = enviar(context, ACTION_SINCRONIZAR)

        // Broadcast dirigido solo a esta app (setPackage).
        private fun enviar(context: Context, accion: String) {
            context.sendBroadcast(Intent(accion).setPackage(context.packageName))
        }

        private fun hayWifi(conectividad: ConnectivityManager): Boolean {
            val capacidades = conectividad.getNetworkCapabilities(conectividad.activeNetwork) ?: return false
            return capacidades.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
                capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
    }
}
