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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.pizzeria.data.Cliente
import cl.pizzeria.utilidades.formatearTelefono
import cl.pizzeria.utilidades.validarCliente

// Registro y listado de clientes. Los datos se validan con las funciones del módulo :utilidades.
@Composable
fun PantallaClientes(
    clientes: List<Cliente>,
    cargando: Boolean,
    onRegistrar: (Cliente, (Boolean) -> Unit) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    Column(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Registro de clientes", style = MaterialTheme.typography.titleLarge)

        CampoFormulario("Nombre", nombre, { nombre = it }, errores["nombre"])
        CampoFormulario("Correo electrónico", correo, { correo = it }, errores["correo"], KeyboardType.Email)
        CampoFormulario("Teléfono (ej. +56 912 345 6789)", telefono, { telefono = it }, errores["telefono"], KeyboardType.Phone)
        CampoFormulario("Dirección", direccion, { direccion = it }, errores["direccion"])

        Button(
            onClick = {
                val erroresNuevos = validarCliente(nombre, correo, telefono, direccion)
                errores = erroresNuevos
                if (erroresNuevos.isEmpty()) {
                    val telefonoFormateado = formatearTelefono(telefono) ?: telefono.trim()
                    val cliente = Cliente(nombre.trim(), correo.trim(), telefonoFormateado, direccion.trim())
                    onRegistrar(cliente) { registrado ->
                        if (registrado) {
                            nombre = ""
                            correo = ""
                            telefono = ""
                            direccion = ""
                        }
                    }
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrar cliente")
        }

        Text(
            text = "Clientes registrados (${clientes.size})",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
        // Primero el cliente más reciente.
        clientes.asReversed().forEach { cliente ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = cliente.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text = cliente.correo)
                    Text(text = cliente.telefono)
                    Text(text = cliente.direccion)
                }
            }
        }
    }
}
