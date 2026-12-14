package cl.pizzeria.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.pizzeria.data.Producto
import cl.pizzeria.utilidades.formatearPrecio
import kotlin.math.roundToInt

// Carta de productos de la pizzería (solo lectura).
@Composable
fun PantallaProductos(menu: List<Producto>) {
    Column(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Carta de productos", style = MaterialTheme.typography.titleLarge)

        menu.forEach { producto ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = producto.nombre, style = MaterialTheme.typography.titleMedium)
                        Text(text = producto.categoria.etiqueta, style = MaterialTheme.typography.bodySmall)
                        if (producto.esPromocionable) {
                            Text(
                                text = "Promoción: ${(producto.descuento * 100).roundToInt()}% de descuento",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                    Text(text = formatearPrecio(producto.precio), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
