package cl.pizzeria.app

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import cl.pizzeria.app.proveedor.PedidosProvider
import cl.pizzeria.data.Pedido
import cl.pizzeria.data.Repartidor
import cl.pizzeria.utilidades.formatearPrecio

// Texto legible de un pedido, listo para enviar por correo o mensaje.
fun Pedido.comoTexto(): String = buildString {
    appendLine("Pedido #$id - ${cliente.nombre}")
    appendLine("Estado: ${estado.etiqueta}")
    lineas.forEach { appendLine("- ${it.producto.nombre} x${it.cantidad} = ${formatearPrecio(it.subtotal)}") }
    if (descuentoTotal > 0) appendLine("Descuento: -${formatearPrecio(descuentoTotal)}")
    appendLine("Total: ${formatearPrecio(total)}")
    repartidor?.let { appendLine("Repartidor: ${it.nombre}") }
    if (notas.isNotBlank()) appendLine("Notas: $notas")
}.trim()

// Intent IMPLÍCITO (ACTION_SEND): no se nombra la app de destino; Android muestra el selector con las que
// pueden recibir texto (correo, mensajes, WhatsApp, etc.).
fun compartirTexto(context: Context, asunto: String, texto: String) {
    val envio = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, asunto)
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    context.startActivity(Intent.createChooser(envio, "Compartir pedido"))
}

// Intent implícito (ACTION_DIAL): abre el marcador con el número listo; no necesita permiso de llamadas.
fun llamarRepartidor(context: Context, repartidor: Repartidor) {
    val numero = repartidor.telefono.filter { it.isDigit() || it == '+' }
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", numero, null)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Este dispositivo no tiene aplicación de teléfono.", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Exporta todos los pedidos en formato CSV leyéndolos a través del Content Provider (así se comprueba que el
 * proveedor funciona de punta a punta) y los comparte con otra app mediante un intent implícito.
 */
fun exportarPedidos(context: Context) {
    val csv = leerPedidosComoCsv(context)
    compartirTexto(context, "Pedidos Pizzería App", csv)
}

private fun leerPedidosComoCsv(context: Context): String {
    val filas = StringBuilder(PedidosProvider.COLUMNAS.joinToString(",")).append('\n')
    context.contentResolver.query(PedidosProvider.URI_PEDIDOS, null, null, null, null)?.use { cursor ->
        while (cursor.moveToNext()) {
            val valores = PedidosProvider.COLUMNAS.map { columna ->
                val texto = cursor.getString(cursor.getColumnIndexOrThrow(columna)) ?: ""
                "\"" + texto.replace("\"", "\"\"") + "\""
            }
            filas.append(valores.joinToString(",")).append('\n')
        }
    }
    return filas.toString().trim()
}
