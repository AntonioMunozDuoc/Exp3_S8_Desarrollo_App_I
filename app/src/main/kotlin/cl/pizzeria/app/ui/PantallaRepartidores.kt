package cl.pizzeria.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.pizzeria.data.EstadoPedido
import cl.pizzeria.data.Pedido
import cl.pizzeria.data.Repartidor

// Seguimiento de repartidores: cuántos pedidos llevan en camino, cuáles son y cuántos han entregado.
@Composable
fun PantallaRepartidores(
    repartidores: List<Repartidor>,
    pedidos: List<Pedido>,
    onLlamar: (Repartidor) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(text = "Seguimiento de repartidores", style = MaterialTheme.typography.titleLarge)
        }
        items(items = repartidores, key = { it.id }) { repartidor ->
            val enCamino = pedidos.filter {
                it.estado == EstadoPedido.EN_CAMINO && it.repartidor?.id == repartidor.id
            }
            val entregados = pedidos.count {
                it.estado == EstadoPedido.ENTREGADO && it.repartidor?.id == repartidor.id
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = repartidor.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = repartidor.telefono)
                    Text(
                        text = if (enCamino.isEmpty()) "Disponible" else "En ruta con ${enCamino.size} pedido(s)",
                        color = if (enCamino.isEmpty()) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    )
                    enCamino.forEach { Text(text = "• Pedido #${it.id} · ${it.cliente.nombre}") }
                    Text(text = "Entregas completadas: $entregados", style = MaterialTheme.typography.bodySmall)
                    Row(modifier = Modifier.padding(top = 4.dp)) {
                        OutlinedButton(onClick = { onLlamar(repartidor) }) {
                            Icon(imageVector = Icons.Default.Call, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Llamar")
                        }
                    }
                }
            }
        }
    }
}
