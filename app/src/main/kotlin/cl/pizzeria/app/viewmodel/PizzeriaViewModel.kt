package cl.pizzeria.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.pizzeria.app.Dependencias
import cl.pizzeria.data.Cliente
import cl.pizzeria.data.EstadoPedido
import cl.pizzeria.data.Pedido
import cl.pizzeria.data.Producto
import cl.pizzeria.data.Repartidor
import cl.pizzeria.data.ResumenPizzeria
import cl.pizzeria.utilidades.formatearPrecio
import kotlinx.coroutines.launch

// Estado del indicador de progreso: si hay una tarea en curso y el mensaje que se muestra al usuario.
data class EstadoCarga(
    val cargando: Boolean = false,
    val mensaje: String = ""
)

/**
 * Conecta el módulo de datos con la interfaz. Expone LiveData para que Compose los observe con observeAsState().
 * Cada actividad tiene su propia instancia, pero todas leen el mismo repositorio ([Dependencias.repositorio]),
 * por eso las listas se refrescan cada vez que una pantalla vuelve a mostrarse.
 */
class PizzeriaViewModel : ViewModel() {

    private val repositorio = Dependencias.repositorio

    private val _estadoCarga = MutableLiveData(EstadoCarga())
    val estadoCarga: LiveData<EstadoCarga> = _estadoCarga

    private val _resumen = MutableLiveData<ResumenPizzeria?>(null)
    val resumen: LiveData<ResumenPizzeria?> = _resumen

    private val _clientes = MutableLiveData<List<Cliente>>(emptyList())
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _pedidos = MutableLiveData<List<Pedido>>(emptyList())
    val pedidos: LiveData<List<Pedido>> = _pedidos

    // Mensaje puntual para mostrar en un Snackbar (null cuando ya se mostró).
    private val _aviso = MutableLiveData<String?>(null)
    val aviso: LiveData<String?> = _aviso

    val menu: List<Producto> get() = repositorio.menu
    val repartidores: List<Repartidor> get() = repositorio.repartidores

    // Pantallas secundarias: la primera vez muestra "Cargando datos..."; después solo refresca las listas.
    fun cargarDatos() {
        if (repositorio.datosYaCargados) {
            actualizarListas()
            return
        }
        ejecutarConProgreso("Cargando datos...") {
            repositorio.cargarDatosIniciales()
            actualizarListas()
        }
    }

    // Pantalla de inicio: además de los datos, genera el resumen.
    fun cargarResumen() {
        ejecutarConProgreso("Cargando datos...") {
            repositorio.cargarDatosIniciales()
            actualizarListas()
            mostrarProgreso("Generando resumen...")
            _resumen.value = repositorio.generarResumen()
        }
    }

    // `alTerminar` recibe true si el cliente se registró (false si ya existía), para que el formulario se limpie.
    fun registrarCliente(cliente: Cliente, alTerminar: (Boolean) -> Unit) {
        ejecutarConProgreso("Guardando cliente...") {
            val registrado = repositorio.registrarCliente(cliente)
            actualizarListas()
            _aviso.value = if (registrado) {
                "Cliente registrado correctamente."
            } else {
                "Ese cliente ya está registrado (mismo nombre y correo)."
            }
            alTerminar(registrado)
        }
    }

    fun registrarPedido(
        cliente: Cliente,
        producto: Producto,
        cantidad: Int,
        notas: String,
        alTerminar: (Boolean) -> Unit
    ) {
        ejecutarConProgreso("Guardando pedido...") {
            val pedido = repositorio.registrarPedido(cliente, producto, cantidad, notas)
            actualizarListas()
            _aviso.value = "Pedido #${pedido.id} registrado. Total: ${formatearPrecio(pedido.total)}"
            alTerminar(true)
        }
    }

    // Botón "Actualizar" de cada pedido: lo pasa al estado siguiente (Pendiente -> En camino -> Entregado).
    fun avanzarPedido(pedido: Pedido, alTerminar: (Pedido) -> Unit) {
        val siguiente = pedido.estado.siguiente ?: return
        cambiarEstado(pedido, siguiente, alTerminar)
    }

    fun cancelarPedido(pedido: Pedido, alTerminar: (Pedido) -> Unit) {
        cambiarEstado(pedido, EstadoPedido.CANCELADO, alTerminar)
    }

    private fun cambiarEstado(pedido: Pedido, nuevoEstado: EstadoPedido, alTerminar: (Pedido) -> Unit) {
        ejecutarConProgreso("Actualizando pedido...") {
            val actualizado = repositorio.cambiarEstado(pedido.id, nuevoEstado)
            actualizarListas()
            if (actualizado == null) {
                _aviso.value = "No se pudo actualizar el pedido #${pedido.id}."
            } else {
                val repartidor = actualizado.repartidor?.let { " con ${it.nombre}" } ?: ""
                _aviso.value = "Pedido #${actualizado.id}: ${actualizado.estado.etiqueta.lowercase()}$repartidor."
                alTerminar(actualizado)
            }
        }
    }

    fun avisoMostrado() {
        _aviso.value = null
    }

    private fun actualizarListas() {
        _clientes.value = repositorio.obtenerClientes()
        _pedidos.value = repositorio.obtenerPedidos()
    }

    private fun mostrarProgreso(mensaje: String) {
        _estadoCarga.value = EstadoCarga(cargando = true, mensaje = mensaje)
    }

    // Enciende el indicador, corre la tarea y lo apaga al terminar (incluso si falla). Ignora la orden si ya hay una tarea.
    private fun ejecutarConProgreso(mensaje: String, tarea: suspend () -> Unit) {
        if (_estadoCarga.value?.cargando == true) return
        viewModelScope.launch {
            mostrarProgreso(mensaje)
            try {
                tarea()
            } finally {
                // Se conserva el último mensaje para que no desaparezca durante el Fade Out del indicador.
                val actual = _estadoCarga.value ?: EstadoCarga()
                _estadoCarga.value = actual.copy(cargando = false)
            }
        }
    }
}
