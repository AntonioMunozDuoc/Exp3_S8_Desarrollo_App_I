package cl.pizzeria.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.pizzeria.data.Cliente
import cl.pizzeria.data.LineaPedido
import cl.pizzeria.data.Producto
import cl.pizzeria.utilidades.formatearPrecio
import cl.pizzeria.utilidades.validarCantidad

private const val MAX_NOTAS = 120

/**
 * Formulario de pedido. Las validaciones se calculan en cada cambio (tiempo real): el botón "Confirmar pedido"
 * solo se habilita cuando cliente, producto, cantidad y notas son válidos, y el total estimado se actualiza solo.
 */
@Composable
fun PantallaNuevoPedido(
    clientes: List<Cliente>,
    menu: List<Producto>,
    cargando: Boolean,
    onConfirmar: (Cliente, Producto, Int, String, (Boolean) -> Unit) -> Unit
) {
    var indiceCliente by rememberSaveable { mutableStateOf(-1) }
    var idProducto by rememberSaveable { mutableStateOf(-1) }
    var cantidad by rememberSaveable { mutableStateOf("1") }
    var notas by rememberSaveable { mutableStateOf("") }

    // Todo se deriva del estado actual, así los mensajes de error aparecen y desaparecen mientras se escribe.
    val cliente = clientes.getOrNull(indiceCliente)
    val producto = menu.firstOrNull { it.id == idProducto }
    val errorCantidad = validarCantidad(cantidad)["cantidad"]
    val errorNotas = if (notas.length > MAX_NOTAS) "Máximo $MAX_NOTAS caracteres." else null
    val cantidadNumero = cantidad.trim().toIntOrNull()
    val formularioValido = cliente != null && producto != null && errorCantidad == null && errorNotas == null

    Column(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Nuevo pedido", style = MaterialTheme.typography.titleLarge)

        Text(text = "1. Selecciona el cliente", style = MaterialTheme.typography.titleMedium)
        if (clientes.isEmpty()) {
            Text(text = "Primero registra un cliente en la sección Clientes.")
        }
        clientes.forEachIndexed { indice, c ->
            OpcionSeleccionable(
                texto = c.nombre,
                seleccionado = indice == indiceCliente,
                onSeleccionar = { indiceCliente = indice }
            )
        }
        if (cliente == null && clientes.isNotEmpty()) MensajeError("Selecciona un cliente.")

        Text(text = "2. Selecciona el producto", style = MaterialTheme.typography.titleMedium)
        menu.forEach { p ->
            OpcionSeleccionable(
                texto = "${p.nombre} · ${formatearPrecio(p.precio)}",
                seleccionado = p.id == idProducto,
                onSeleccionar = { idProducto = p.id }
            )
        }
        if (producto == null) MensajeError("Selecciona un producto.")

        Text(text = "3. Indica la cantidad", style = MaterialTheme.typography.titleMedium)
        CampoFormulario("Cantidad (1 a 100)", cantidad, { cantidad = it }, errorCantidad, KeyboardType.Number)

        OutlinedTextField(
            value = notas,
            onValueChange = { notas = it },
            label = { Text("Observaciones (opcional)") },
            isError = errorNotas != null,
            supportingText = { Text(errorNotas ?: "${notas.length}/$MAX_NOTAS") },
            modifier = Modifier.fillMaxWidth()
        )

        // Total estimado (con descuento) mientras el formulario tenga datos suficientes.
        if (producto != null && cantidadNumero != null && errorCantidad == null) {
            val linea = LineaPedido(producto, cantidadNumero)
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "Total estimado", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = formatearPrecio(linea.subtotal - linea.descuento),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (linea.descuento > 0) {
                        Text(text = "Incluye descuento de ${formatearPrecio(linea.descuento)}")
                    }
                }
            }
        }

        Button(
            onClick = {
                if (cliente != null && producto != null && cantidadNumero != null) {
                    onConfirmar(cliente, producto, cantidadNumero, notas) { registrado ->
                        if (registrado) {
                            indiceCliente = -1
                            idProducto = -1
                            cantidad = "1"
                            notas = ""
                        }
                    }
                }
            },
            enabled = formularioValido && !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Confirmar pedido")
        }
    }
}
