package cl.pizzeria.data

// Producto del menú. `descuento` va en decimal (0.15 = 15%) y es 0.0 si no tiene promoción.
data class Producto(
    val id: Int,
    val nombre: String,
    val categoria: Categoria,
    val precio: Double,
    val descuento: Double = 0.0
) {
    init {
        require(nombre.isNotBlank()) { "El producto debe tener nombre." }
        require(precio >= 0) { "El precio de '$nombre' no puede ser negativo." }
    }

    val esPromocionable: Boolean get() = descuento > 0.0
}
