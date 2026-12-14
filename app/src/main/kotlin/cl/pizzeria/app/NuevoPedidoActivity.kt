package cl.pizzeria.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import cl.pizzeria.app.ui.MarcoPantalla
import cl.pizzeria.app.ui.Pantalla
import cl.pizzeria.app.ui.PantallaNuevoPedido
import cl.pizzeria.app.viewmodel.EstadoCarga

// Formulario para registrar un pedido nuevo (validación en tiempo real).
class NuevoPedidoActivity : ActividadBase() {

    @Composable
    override fun Contenido() {
        val estadoCarga by viewModel.estadoCarga.observeAsState(EstadoCarga())
        val clientes by viewModel.clientes.observeAsState(emptyList())

        MarcoPantalla(pantalla = Pantalla.NUEVO_PEDIDO, viewModel = viewModel) {
            PantallaNuevoPedido(
                clientes = clientes,
                menu = viewModel.menu,
                cargando = estadoCarga.cargando,
                onConfirmar = { cliente, producto, cantidad, notas, alTerminar ->
                    viewModel.registrarPedido(cliente, producto, cantidad, notas, alTerminar)
                }
            )
        }
    }
}
