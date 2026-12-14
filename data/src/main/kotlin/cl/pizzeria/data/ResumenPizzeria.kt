package cl.pizzeria.data

// Datos que muestra la pantalla de inicio: totales, pedidos en curso y último cliente registrado.
data class ResumenPizzeria(
    val totalClientes: Int,
    val totalPedidos: Int,
    val pedidosEnCurso: Int,
    val ultimoCliente: String?
) {
    val mensaje: String
        get() = "Hay $totalClientes cliente(s) registrado(s) y $totalPedidos pedido(s) realizado(s), " +
            "$pedidosEnCurso en curso. Último cliente: ${ultimoCliente ?: "sin registros"}."
}
