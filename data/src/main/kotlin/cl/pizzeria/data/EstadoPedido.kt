package cl.pizzeria.data

// Ciclo de vida de un pedido: PENDIENTE -> EN_CAMINO -> ENTREGADO. Se puede cancelar mientras no esté finalizado.
enum class EstadoPedido(val etiqueta: String) {
    PENDIENTE("Pendiente"),
    EN_CAMINO("En camino"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado");

    // ENTREGADO y CANCELADO ya no admiten más cambios.
    val esFinal: Boolean get() = this == ENTREGADO || this == CANCELADO

    // Siguiente estado al "actualizar" un pedido (null si ya terminó).
    val siguiente: EstadoPedido?
        get() = when (this) {
            PENDIENTE -> EN_CAMINO
            EN_CAMINO -> ENTREGADO
            else -> null
        }
}
