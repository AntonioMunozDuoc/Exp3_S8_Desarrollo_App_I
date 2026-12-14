package cl.pizzeria.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import cl.pizzeria.app.ui.MarcoPantalla
import cl.pizzeria.app.ui.Pantalla
import cl.pizzeria.app.ui.PantallaRepartidores

// Seguimiento de repartidores y de los pedidos que llevan en camino.
class RepartidoresActivity : ActividadBase() {

    @Composable
    override fun Contenido() {
        val context = LocalContext.current
        val pedidos by viewModel.pedidos.observeAsState(emptyList())

        MarcoPantalla(pantalla = Pantalla.REPARTIDORES, viewModel = viewModel) {
            PantallaRepartidores(
                repartidores = viewModel.repartidores,
                pedidos = pedidos,
                onLlamar = { repartidor -> llamarRepartidor(context, repartidor) }
            )
        }
    }
}
