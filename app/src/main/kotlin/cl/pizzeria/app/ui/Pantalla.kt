package cl.pizzeria.app.ui

import android.app.Activity
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import cl.pizzeria.app.ClientesActivity
import cl.pizzeria.app.MainActivity
import cl.pizzeria.app.NuevoPedidoActivity
import cl.pizzeria.app.PedidosActivity
import cl.pizzeria.app.ProductosActivity
import cl.pizzeria.app.RepartidoresActivity

// Pantallas de la app. Cada una es una Activity distinta y trae el título y el ícono que usa el menú desplegable.
enum class Pantalla(val titulo: String, val icono: ImageVector, val destino: Class<out Activity>) {
    INICIO("Inicio", Icons.Default.Home, MainActivity::class.java),
    PEDIDOS("Pedidos", Icons.AutoMirrored.Filled.List, PedidosActivity::class.java),
    NUEVO_PEDIDO("Nuevo pedido", Icons.Default.Add, NuevoPedidoActivity::class.java),
    CLIENTES("Clientes", Icons.Default.Person, ClientesActivity::class.java),
    PRODUCTOS("Productos", Icons.Default.ShoppingCart, ProductosActivity::class.java),
    REPARTIDORES("Repartidores", Icons.Default.Place, RepartidoresActivity::class.java)
}

// Intent EXPLÍCITO: se indica la clase exacta de la Activity de destino. Se apila sobre la actual, así el
// botón Atrás vuelve a la pantalla de origen. Usa el Fade del sistema como transición.
fun abrirPantalla(context: Context, destino: Pantalla) {
    val intent = Intent(context, destino.destino)
    if (destino == Pantalla.INICIO) {
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }
    val transicion = ActivityOptions.makeCustomAnimation(context, android.R.anim.fade_in, android.R.anim.fade_out)
    context.startActivity(intent, transicion.toBundle())
}

// Navegación desde el menú desplegable: igual que abrirPantalla, pero cierra la pantalla actual para no
// acumular actividades al saltar entre secciones (Inicio siempre queda debajo).
fun navegarDesdeMenu(context: Context, actual: Pantalla, destino: Pantalla) {
    if (destino == actual) return
    abrirPantalla(context, destino)
    if (actual != Pantalla.INICIO && destino != Pantalla.INICIO) {
        (context as? Activity)?.finish()
    }
}
