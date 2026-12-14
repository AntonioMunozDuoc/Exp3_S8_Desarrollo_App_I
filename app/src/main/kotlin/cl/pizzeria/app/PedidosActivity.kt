package cl.pizzeria.app

import android.content.Intent
import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import cl.pizzeria.app.servicio.SeguimientoPedidosService
import cl.pizzeria.app.ui.MarcoPantalla
import cl.pizzeria.app.ui.Pantalla
import cl.pizzeria.app.ui.PantallaPedidos
import cl.pizzeria.app.ui.abrirPantalla
import cl.pizzeria.app.viewmodel.EstadoCarga
import cl.pizzeria.data.EstadoPedido

/**
 * Gestión de pedidos: listado, actualización de estado, cancelación y exportación. Tiene un Intent Filter
 * (en el manifest) para abrirse desde el enlace pizzeria://pedido/{id} de una confirmación de pedido.
 */
class PedidosActivity : ActividadBase() {

    // Pedido que se debe resaltar (viene del enlace externo); null si se abrió desde la app.
    private var pedidoDestacado by mutableStateOf<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        pedidoDestacado = idDesdeEnlace(intent)
        super.onCreate(savedInstanceState)
    }

    // La actividad es singleTop: un segundo enlace llega aquí en lugar de crear otra pantalla.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pedidoDestacado = idDesdeEnlace(intent)
    }

    // pizzeria://pedido/12 -> 12
    private fun idDesdeEnlace(intent: Intent): Int? =
        if (intent.action == Intent.ACTION_VIEW) intent.data?.lastPathSegment?.toIntOrNull() else null

    @Composable
    override fun Contenido() {
        val context = LocalContext.current
        val estadoCarga by viewModel.estadoCarga.observeAsState(EstadoCarga())
        val pedidos by viewModel.pedidos.observeAsState(emptyList())

        MarcoPantalla(pantalla = Pantalla.PEDIDOS, viewModel = viewModel) {
            PantallaPedidos(
                pedidos = pedidos,
                cargando = estadoCarga.cargando,
                pedidoDestacado = pedidoDestacado,
                onNuevoPedido = { abrirPantalla(context, Pantalla.NUEVO_PEDIDO) },
                onExportar = { exportarPedidos(context) },
                onAvanzar = { pedido ->
                    viewModel.avanzarPedido(pedido) { actualizado ->
                        // Al salir a reparto o entregarse, el servicio avisa al cliente en segundo plano.
                        if (actualizado.estado == EstadoPedido.EN_CAMINO || actualizado.estado == EstadoPedido.ENTREGADO) {
                            SeguimientoPedidosService.iniciar(applicationContext, actualizado)
                        }
                    }
                },
                onCancelar = { pedido -> viewModel.cancelarPedido(pedido) { } },
                onCompartir = { pedido -> compartirTexto(context, "Pedido #${pedido.id}", pedido.comoTexto()) }
            )
        }
    }
}
