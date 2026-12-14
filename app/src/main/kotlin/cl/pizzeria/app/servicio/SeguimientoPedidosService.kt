package cl.pizzeria.app.servicio

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import cl.pizzeria.app.Dependencias
import cl.pizzeria.app.PedidosActivity
import cl.pizzeria.app.notificaciones.Notificaciones
import cl.pizzeria.data.EstadoPedido
import cl.pizzeria.data.Pedido
import cl.pizzeria.utilidades.formatearPrecio
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Started Service que avisa al cliente cuando su pedido va EN_CAMINO o fue ENTREGADO.
 *
 * Se ejecuta como servicio en primer plano (foreground service): muestra una notificación discreta mientras
 * trabaja, lo que impide que Android lo detenga si el usuario sale de la app. Al terminar el aviso se detiene solo.
 */
class SeguimientoPedidosService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val idPedido = intent?.getIntExtra(EXTRA_ID_PEDIDO, -1) ?: -1
        val estado = intent?.getStringExtra(EXTRA_ESTADO)?.let { nombre ->
            EstadoPedido.entries.firstOrNull { it.name == nombre }
        }

        // Android obliga a llamar a startForeground poco después de startForegroundService.
        val avisoServicio = Notificaciones.construir(
            context = this,
            canal = Notificaciones.CANAL_SERVICIO,
            titulo = "Enviando aviso al cliente",
            texto = "Pedido #$idPedido"
        ).setOngoing(true).build()
        ServiceCompat.startForeground(
            this,
            ID_NOTIFICACION_SERVICIO,
            avisoServicio,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        )

        if (estado == null || (estado != EstadoPedido.EN_CAMINO && estado != EstadoPedido.ENTREGADO)) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        scope.launch {
            delay(DEMORA_ENVIO_MS) // Simula el envío del aviso (red, servidor de mensajería, etc.).
            Dependencias.repositorio.obtenerPedido(idPedido)?.let { pedido ->
                notificarCliente(pedido, estado)
            }
            stopSelf(startId)
        }
        return START_NOT_STICKY
    }

    private fun notificarCliente(pedido: Pedido, estado: EstadoPedido) {
        val nombre = pedido.cliente.nombre.substringBefore(' ')
        val (titulo, texto) = when (estado) {
            EstadoPedido.EN_CAMINO -> Pair(
                "Tu pedido #${pedido.id} va en camino",
                "Hola $nombre, ${pedido.repartidor?.nombre ?: "nuestro repartidor"} salió con tu pedido. " +
                    "Total: ${formatearPrecio(pedido.total)}."
            )
            else -> Pair(
                "Tu pedido #${pedido.id} llegó",
                "¡Buen provecho, $nombre! Gracias por preferir nuestra pizzería."
            )
        }

        // Al tocar el aviso se abre el pedido mediante el enlace pizzeria://pedido/{id} (Intent Filter de PedidosActivity).
        val abrirPedido = Intent(
            Intent.ACTION_VIEW,
            "pizzeria://pedido/${pedido.id}".toUri(),
            this,
            PedidosActivity::class.java
        )
        val notificacion = Notificaciones.construir(
            context = this,
            canal = Notificaciones.CANAL_CLIENTES,
            titulo = titulo,
            texto = texto,
            alTocar = Notificaciones.abrir(this, pedido.id, abrirPedido)
        ).build()
        Notificaciones.publicar(this, pedido.id * 10 + estado.ordinal, notificacion)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    // Servicio "started": no admite enlazarse desde otros componentes.
    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val EXTRA_ID_PEDIDO = "id_pedido"
        private const val EXTRA_ESTADO = "estado"
        private const val ID_NOTIFICACION_SERVICIO = 1
        private const val DEMORA_ENVIO_MS = 3000L

        // Intent explícito hacia el servicio (se indica la clase exacta).
        fun iniciar(context: Context, pedido: Pedido) {
            val intent = Intent(context, SeguimientoPedidosService::class.java)
                .putExtra(EXTRA_ID_PEDIDO, pedido.id)
                .putExtra(EXTRA_ESTADO, pedido.estado.name)
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
