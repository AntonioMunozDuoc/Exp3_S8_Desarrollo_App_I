package cl.pizzeria.app

import androidx.compose.runtime.Composable
import cl.pizzeria.app.ui.MarcoPantalla
import cl.pizzeria.app.ui.Pantalla
import cl.pizzeria.app.ui.PantallaProductos

// Carta de productos (solo lectura).
class ProductosActivity : ActividadBase() {

    @Composable
    override fun Contenido() {
        MarcoPantalla(pantalla = Pantalla.PRODUCTOS, viewModel = viewModel) {
            PantallaProductos(menu = viewModel.menu)
        }
    }
}
