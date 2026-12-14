package cl.pizzeria.app.proveedor

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import androidx.core.net.toUri
import cl.pizzeria.app.Dependencias
import cl.pizzeria.data.Pedido
import kotlinx.coroutines.runBlocking

/**
 * Content Provider de solo lectura que comparte los pedidos con otras aplicaciones.
 *
 *   content://cl.pizzeria.app.provider/pedidos       -> todos los pedidos
 *   content://cl.pizzeria.app.provider/pedidos/{id}  -> un pedido
 *
 * El manifest lo protege con el permiso cl.pizzeria.app.permission.LEER_PEDIDOS: una app externa debe declararlo
 * (y el usuario aceptarlo) para consultar los datos. Esta misma app lo usa para exportar la lista de pedidos.
 */
class PedidosProvider : ContentProvider() {

    private val coincidencias = UriMatcher(UriMatcher.NO_MATCH).apply {
        addURI(AUTORIDAD, "pedidos", PEDIDOS)
        addURI(AUTORIDAD, "pedidos/#", PEDIDO_POR_ID)
    }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val repositorio = Dependencias.repositorio
        // Si otra app consulta antes de abrir la pantalla principal, se cargan los datos de ejemplo primero.
        runBlocking { repositorio.cargarDatosIniciales() }

        val pedidos = when (coincidencias.match(uri)) {
            PEDIDOS -> repositorio.obtenerPedidos()
            PEDIDO_POR_ID -> listOfNotNull(repositorio.obtenerPedido(ContentUris.parseId(uri).toInt()))
            else -> throw IllegalArgumentException("URI desconocida: $uri")
        }

        val columnas = projection?.map { it } ?: COLUMNAS
        val cursor = MatrixCursor(columnas.toTypedArray())
        pedidos.forEach { pedido -> cursor.addRow(columnas.map { valorDe(pedido, it) }) }
        return cursor
    }

    private fun valorDe(pedido: Pedido, columna: String): Any? = when (columna) {
        COL_ID -> pedido.id
        COL_CLIENTE -> pedido.cliente.nombre
        COL_ESTADO -> pedido.estado.etiqueta
        COL_TOTAL -> pedido.total
        COL_DETALLE -> pedido.lineas.joinToString("; ") { "${it.producto.nombre} x${it.cantidad}" }
        COL_REPARTIDOR -> pedido.repartidor?.nombre
        else -> throw IllegalArgumentException("Columna desconocida: $columna")
    }

    override fun getType(uri: Uri): String = when (coincidencias.match(uri)) {
        PEDIDOS -> "vnd.android.cursor.dir/vnd.$AUTORIDAD.pedido"
        PEDIDO_POR_ID -> "vnd.android.cursor.item/vnd.$AUTORIDAD.pedido"
        else -> throw IllegalArgumentException("URI desconocida: $uri")
    }

    // Los pedidos se gestionan solo desde la app: el proveedor exporta datos, no los modifica.
    override fun insert(uri: Uri, values: ContentValues?): Uri? =
        throw UnsupportedOperationException("El proveedor es de solo lectura.")

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("El proveedor es de solo lectura.")

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("El proveedor es de solo lectura.")

    companion object {
        const val AUTORIDAD = "cl.pizzeria.app.provider"
        val URI_PEDIDOS: Uri = "content://$AUTORIDAD/pedidos".toUri()

        const val COL_ID = "id"
        const val COL_CLIENTE = "cliente"
        const val COL_ESTADO = "estado"
        const val COL_TOTAL = "total"
        const val COL_DETALLE = "detalle"
        const val COL_REPARTIDOR = "repartidor"
        val COLUMNAS = listOf(COL_ID, COL_CLIENTE, COL_ESTADO, COL_TOTAL, COL_DETALLE, COL_REPARTIDOR)

        private const val PEDIDOS = 1
        private const val PEDIDO_POR_ID = 2
    }
}
