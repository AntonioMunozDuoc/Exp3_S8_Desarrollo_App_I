package cl.pizzeria.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import cl.pizzeria.app.ui.MarcoPantalla
import cl.pizzeria.app.ui.Pantalla
import cl.pizzeria.app.ui.PantallaClientes
import cl.pizzeria.app.viewmodel.EstadoCarga

// Registro y listado de clientes.
class ClientesActivity : ActividadBase() {

    @Composable
    override fun Contenido() {
        val estadoCarga by viewModel.estadoCarga.observeAsState(EstadoCarga())
        val clientes by viewModel.clientes.observeAsState(emptyList())

        MarcoPantalla(pantalla = Pantalla.CLIENTES, viewModel = viewModel) {
            PantallaClientes(
                clientes = clientes,
                cargando = estadoCarga.cargando,
                onRegistrar = { cliente, alTerminar -> viewModel.registrarCliente(cliente, alTerminar) }
            )
        }
    }
}
