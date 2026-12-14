package cl.pizzeria.data

import cl.pizzeria.utilidades.Registro
import kotlinx.coroutines.delay

/**
 * Repositorio en memoria. Las funciones suspendidas simulan una demora de carga (como una red o una base de datos)
 * para que la interfaz muestre los indicadores de progreso.
 *
 * Ahora lo usan varios componentes a la vez (actividades, servicio, content provider y broadcast receiver, que
 * pueden ejecutarse en hilos distintos), así que todo acceso a las listas pasa por [candado].
 */
class PizzeriaRepository {

    private val candado = Any()
    private val registroClientes = Registro<Cliente>()
    private val listaPedidos = mutableListOf<Pedido>()
    private var siguienteIdPedido = 1
    private var datosCargados = false

    // Momento (milisegundos) de la última sincronización; null si nunca se ha sincronizado.
    @Volatile
    var ultimaSincronizacion: Long? = null
        private set

    // true cuando los datos de ejemplo ya se cargaron (evita mostrar una carga innecesaria al cambiar de pantalla).
    val datosYaCargados: Boolean get() = synchronized(candado) { datosCargados }

    val menu: List<Producto> = listOf(
        Producto(1, "Margarita", Categoria.PIZZA, 8990.0),
        Producto(2, "Pepperoni", Categoria.PIZZA, 10990.0),
        Producto(3, "Gourmet Trufa", Categoria.PIZZA, 15990.0, descuento = 0.15),
        Producto(4, "Combo Familiar", Categoria.PIZZA, 21990.0, descuento = 0.20),
        Producto(5, "Bebida 1,5 L", Categoria.BEBIDA, 2490.0),
        Producto(6, "Queso extra", Categoria.INGREDIENTE, 1200.0)
    )

    val repartidores: List<Repartidor> = listOf(
        Repartidor(1, "Mateo Fuentes", "+56 (911) 222-3344"),
        Repartidor(2, "Valentina Paredes", "+56 (922) 333-4455"),
        Repartidor(3, "Joaquín Núñez", "+56 (933) 444-5566")
    )

    // Carga los datos de ejemplo una sola vez; las siguientes llamadas vuelven de inmediato (sin demora).
    suspend fun cargarDatosIniciales() {
        if (datosYaCargados) return
        delay(DEMORA_CARGA_MS)
        synchronized(candado) {
            if (datosCargados) return
            datosCargados = true

            val camila = Cliente("Camila Soto", "camila.soto@mail.cl", "+56 (912) 345-6789", "Av. Siempre Viva 742")
            val diego = Cliente("Diego Rojas", "diego.rojas@mail.cl", "+56 (987) 654-3210", "Los Aromos 1520")
            registroClientes.registrar(camila)
            registroClientes.registrar(diego)
            listaPedidos.add(Pedido(siguienteIdPedido++, camila, listOf(LineaPedido(menu[2], 2))))
            listaPedidos.add(
                Pedido(
                    id = siguienteIdPedido++,
                    cliente = diego,
                    lineas = listOf(LineaPedido(menu[1], 1), LineaPedido(menu[4], 1)),
                    estado = EstadoPedido.EN_CAMINO,
                    repartidor = repartidores[0]
                )
            )
        }
    }

    suspend fun generarResumen(): ResumenPizzeria {
        delay(DEMORA_RESUMEN_MS)
        return synchronized(candado) {
            ResumenPizzeria(
                totalClientes = registroClientes.cantidad,
                totalPedidos = listaPedidos.size,
                pedidosEnCurso = listaPedidos.count { !it.estado.esFinal },
                ultimoCliente = registroClientes.todos().lastOrNull()?.nombre
            )
        }
    }

    fun obtenerClientes(): List<Cliente> = synchronized(candado) { registroClientes.todos() }

    fun obtenerPedidos(): List<Pedido> = synchronized(candado) { listaPedidos.toList() }

    fun obtenerPedido(id: Int): Pedido? = synchronized(candado) { listaPedidos.firstOrNull { it.id == id } }

    // Devuelve false si ya existía un cliente igual (mismo nombre y correo).
    suspend fun registrarCliente(cliente: Cliente): Boolean {
        delay(DEMORA_GUARDADO_MS)
        return synchronized(candado) { registroClientes.registrar(cliente) }
    }

    suspend fun registrarPedido(cliente: Cliente, producto: Producto, cantidad: Int, notas: String = ""): Pedido {
        delay(DEMORA_GUARDADO_MS)
        return synchronized(candado) {
            val pedido = Pedido(
                id = siguienteIdPedido++,
                cliente = cliente,
                lineas = listOf(LineaPedido(producto, cantidad)),
                notas = notas.trim()
            )
            listaPedidos.add(pedido)
            pedido
        }
    }

    /**
     * Pasa el pedido a [nuevoEstado] si el cambio es válido: avanzar al estado siguiente o cancelar un pedido que
     * todavía no termina. Al pasar a EN_CAMINO se asigna el repartidor con menos entregas en curso.
     * Devuelve el pedido actualizado, o null si no existe o el cambio no está permitido.
     */
    suspend fun cambiarEstado(idPedido: Int, nuevoEstado: EstadoPedido): Pedido? {
        delay(DEMORA_GUARDADO_MS)
        return synchronized(candado) {
            val indice = listaPedidos.indexOfFirst { it.id == idPedido }
            if (indice < 0) return@synchronized null

            val actual = listaPedidos[indice]
            val cambioValido = nuevoEstado == actual.estado.siguiente ||
                (nuevoEstado == EstadoPedido.CANCELADO && !actual.estado.esFinal)
            if (!cambioValido) return@synchronized null

            val repartidor = if (nuevoEstado == EstadoPedido.EN_CAMINO) repartidorMasLibre() else actual.repartidor
            val actualizado = actual.conEstado(nuevoEstado, repartidor)
            listaPedidos[indice] = actualizado
            actualizado
        }
    }

    // Simula la sincronización con un servidor externo. Devuelve cuántos pedidos se sincronizaron.
    suspend fun sincronizar(): Int {
        delay(DEMORA_SINCRONIZACION_MS)
        ultimaSincronizacion = System.currentTimeMillis()
        return synchronized(candado) { listaPedidos.size }
    }

    // Debe llamarse dentro de synchronized(candado).
    private fun repartidorMasLibre(): Repartidor = repartidores.minBy { repartidor ->
        listaPedidos.count { it.estado == EstadoPedido.EN_CAMINO && it.repartidor?.id == repartidor.id }
    }

    private companion object {
        const val DEMORA_CARGA_MS = 1200L
        const val DEMORA_RESUMEN_MS = 800L
        const val DEMORA_GUARDADO_MS = 600L
        const val DEMORA_SINCRONIZACION_MS = 1000L
    }
}
