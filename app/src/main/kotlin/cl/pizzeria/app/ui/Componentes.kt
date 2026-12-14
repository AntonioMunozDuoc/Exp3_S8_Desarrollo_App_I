package cl.pizzeria.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.pizzeria.app.viewmodel.EstadoCarga

/**
 * Menú desplegable de la barra superior (DropdownMenu). Cada opción lleva un ícono y navega a su pantalla;
 * la pantalla actual se marca con un check.
 */
@Composable
fun MenuPrincipal(
    pantallaActual: Pantalla,
    onSeleccionar: (Pantalla) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expandido = true }) {
            Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Abrir menú")
        }
        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            Pantalla.entries.forEach { destino ->
                val esActual = destino == pantallaActual
                DropdownMenuItem(
                    text = { Text(destino.titulo) },
                    leadingIcon = { Icon(imageVector = destino.icono, contentDescription = null) },
                    trailingIcon = {
                        if (esActual) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = "Pantalla actual")
                        }
                    },
                    onClick = {
                        expandido = false
                        onSeleccionar(destino)
                    }
                )
            }
        }
    }
}

/**
 * Notificación de progreso: barra lineal + indicador circular con el mensaje de la tarea en curso
 * ("Cargando datos...", "Generando resumen...", etc.). Aparece y desaparece con Fade In/Out.
 */
@Composable
fun IndicadorProgreso(
    estado: EstadoCarga,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = estado.cargando,
        enter = fadeIn(tween(250)) + expandVertically(tween(250)),
        exit = fadeOut(tween(250)) + shrinkVertically(tween(250)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = estado.mensaje, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

// Campo de texto de formulario con mensaje de error debajo.
@Composable
fun CampoFormulario(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    error: String?,
    tipoTeclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = tipoTeclado),
        modifier = Modifier.fillMaxWidth()
    )
}

// Fila con RadioButton para elegir una opción de una lista.
@Composable
fun OpcionSeleccionable(
    texto: String,
    seleccionado: Boolean,
    onSeleccionar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = seleccionado, onClick = onSeleccionar, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = seleccionado, onClick = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = texto)
    }
}

@Composable
fun MensajeError(texto: String) {
    Text(text = texto, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}
