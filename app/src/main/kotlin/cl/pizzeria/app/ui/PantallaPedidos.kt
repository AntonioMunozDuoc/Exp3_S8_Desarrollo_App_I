package cl.pizzeria.app.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.pizzeria.data.EstadoPedido
import cl.pizzeria.data.Pedido
import cl.pizzeria.utilidades.formatearPrecio

/**
 * Listado de pedidos con LazyColumn. Cada tarjeta muestra el nombre del cliente (título), el estado (descripción)
 * y los botones para actualizar o cancelar el pedido. Si la app se abrió desde el enlace pizzeria://pedido/{id},
 * ese pedido queda resaltado y la lista se desplaza hasta él.
 */
@Composable
fun PantallaPedidos(
    pedidos: List<Pedido>,
    cargando: Boolean,
    pedidoDestacado: Int?,
    onNuevoPedido: () -> Unit,
    onExportar: () -> Unit,
    onAvanzar: (Pedido) -> Unit,
    onCancelar: (Pedido) -> Unit,
    onCompartir: (Pedido) -> Unit
) {
    var pedidoACancelar by remember { mutableStateOf<Pedido?>(null) }
    val estadoLista = rememberLazyListState()
    val pedidosOrdenados = remember(pedidos) { pedidos.asReversed() }

    // Se desplaza hasta el pedido del enlace (el índice 0 es la cabecera, por eso se suma 1). Solo se repite si
    // cambia el pedido del enlace, no cada vez que se actualiza otro pedido de la lista.
    val existeDestacado = pedidoDestacado != null && pedidos.any { it.id == pedidoDestacado }
    LaunchedEffect(pedidoDestacado, existeDestacado) {
        val posicion = pedidosOrdenados.indexOfFirst { it.id == pedidoDestacado }
        if (posicion >= 0) estadoLista.animateScrollToItem(posicion + 1)
    }

    LazyColumn(
        state = estadoLista,
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Cabecera(
                cantidad = pedidos.size,
                pedidoDestacado = pedidoDestacado,
                existeDestacado = existeDestacado,
                onNuevoPedido = onNuevoPedido,
                onExportar = onExportar
            )
        }
        items(items = pedidosOrdenados, key = { it.id }) { pedido ->
            TarjetaPedido(
                pedido = pedido,
                destacado = pedido.id == pedidoDestacado,
                cargando = cargando,
                onAvanzar = { onAvanzar(pedido) },
                onCancelar = { pedidoACancelar = pedido },
                onCompartir = { onCompartir(pedido) }
            )
        }
    }

    // Confirmación antes de cancelar: evita cancelar un pedido por un toque accidental.
    pedidoACancelar?.let { pedido ->
        AlertDialog(
            onDismissRequest = { pedidoACancelar = null },
            title = { Text("Cancelar pedido #${pedido.id}") },
            text = { Text("¿Seguro que quieres cancelar el pedido de ${pedido.cliente.nombre}?") },
            confirmButton = {
                TextButton(onClick = {
                    pedidoACancelar = null
                    onCancelar(pedido)
                }) { Text("Sí, cancelar") }
            },
            dismissButton = {
                TextButton(onClick = { pedidoACancelar = null }) { Text("Volver") }
            }
        )
    }
}

@Composable
private fun Cabecera(
    cantidad: Int,
    pedidoDestacado: Int?,
    existeDestacado: Boolean,
    onNuevoPedido: () -> Unit,
    onExportar: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "Pedidos registrados ($cantidad)", style = MaterialTheme.typography.titleLarge)

        if (pedidoDestacado != null) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Text(
                    text = if (existeDestacado) {
                        "Confirmación del pedido #$pedidoDestacado: aquí puedes ver su estado."
                    } else {
                        "No encontramos el pedido #$pedidoDestacado."
                    },
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onNuevoPedido, modifier = Modifier.weight(1f)) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Nuevo pedido")
            }
            OutlinedButton(onClick = onExportar, modifier = Modifier.weight(1f)) {
                Icon(imageVector = Icons.Default.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Exportar")
            }
        }
    }
}

@Composable
private fun TarjetaPedido(
    pedido: Pedido,
    destacado: Boolean,
    cargando: Boolean,
    onAvanzar: () -> Unit,
    onCancelar: () -> Unit,
    onCompartir: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        border = if (destacado) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    // Título: cliente. Descripción: estado del pedido.
                    Text(
                        text = pedido.cliente.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Pedido #${pedido.id} · ${pedido.estado.etiqueta}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorDeEstado(pedido.estado),
                        fontWeight = FontWeight.Medium
                    )
                }
                IconButton(onClick = onCompartir) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "Compartir pedido #${pedido.id}")
                }
            }

            pedido.lineas.forEach { linea ->
                Text(text = "${linea.producto.nombre} x${linea.cantidad} = ${formatearPrecio(linea.subtotal)}")
            }
            if (pedido.descuentoTotal > 0) {
                Text(
                    text = "Descuento: -${formatearPrecio(pedido.descuentoTotal)}",
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            pedido.repartidor?.let { Text(text = "Repartidor: ${it.nombre}") }
            if (pedido.notas.isNotBlank()) {
                Text(text = "Notas: ${pedido.notas}", style = MaterialTheme.typography.bodySmall)
            }
            Text(text = "Total: ${formatearPrecio(pedido.total)}", fontWeight = FontWeight.Bold)

            val siguiente = pedido.estado.siguiente
            if (siguiente == null) {
                Text(text = "Pedido finalizado", style = MaterialTheme.typography.bodySmall)
            } else {
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = onAvanzar, enabled = !cargando, modifier = Modifier.weight(1f)) {
                        Text("Actualizar: ${siguiente.etiqueta}")
                    }
                    OutlinedButton(
                        onClick = onCancelar,
                        enabled = !cargando,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancelar")
                    }
                }
            }
        }
    }
}

@Composable
private fun colorDeEstado(estado: EstadoPedido): Color = when (estado) {
    EstadoPedido.PENDIENTE -> MaterialTheme.colorScheme.onSurfaceVariant
    EstadoPedido.EN_CAMINO -> MaterialTheme.colorScheme.primary
    EstadoPedido.ENTREGADO -> MaterialTheme.colorScheme.tertiary
    EstadoPedido.CANCELADO -> MaterialTheme.colorScheme.error
}
