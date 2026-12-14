package cl.pizzeria.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.pizzeria.app.R
import cl.pizzeria.app.ui.theme.PizzeriaTheme
import cl.pizzeria.data.ResumenPizzeria

/**
 * Pantalla principal: logotipo (Image), resumen de la aplicación (Text) y botones de navegación hacia las demás
 * actividades. Usa Column y Row; el ancho máximo de 640 dp y el scroll la adaptan a tablets y pantallas pequeñas.
 */
@Composable
fun PantallaInicio(
    resumen: ResumenPizzeria?,
    cargando: Boolean,
    onNavegar: (Pantalla) -> Unit,
    onSincronizar: () -> Unit,
    onActualizar: () -> Unit
) {
    Column(
        modifier = Modifier
            .widthIn(max = 640.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_pizzeria),
            contentDescription = "Logotipo de la pizzería",
            modifier = Modifier.size(120.dp)
        )
        Text(
            text = "Pizzería App",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Gestiona clientes, pedidos y repartidores en un solo lugar. Registra un pedido, sigue su " +
                "entrega y avisa al cliente cuando su pizza va en camino.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        // El resumen aparece con Fade In cuando el módulo de datos termina de generarlo.
        AnimatedVisibility(
            visible = resumen != null,
            enter = fadeIn(tween(500)) + expandVertically(tween(500)),
            exit = fadeOut(tween(300)) + shrinkVertically(tween(300))
        ) {
            if (resumen != null) {
                ContenidoResumen(resumen)
            }
        }
        if (resumen == null && !cargando) {
            Text(text = "Aún no hay datos para mostrar.")
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotonPantalla(Pantalla.PEDIDOS, Modifier.weight(1f), principal = true) { onNavegar(Pantalla.PEDIDOS) }
                BotonPantalla(Pantalla.NUEVO_PEDIDO, Modifier.weight(1f), principal = true) {
                    onNavegar(Pantalla.NUEVO_PEDIDO)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BotonPantalla(Pantalla.CLIENTES, Modifier.weight(1f)) { onNavegar(Pantalla.CLIENTES) }
                BotonPantalla(Pantalla.REPARTIDORES, Modifier.weight(1f)) { onNavegar(Pantalla.REPARTIDORES) }
            }
            BotonPantalla(Pantalla.PRODUCTOS, Modifier.fillMaxWidth()) { onNavegar(Pantalla.PRODUCTOS) }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onActualizar, enabled = !cargando, modifier = Modifier.weight(1f)) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Actualizar")
            }
            OutlinedButton(onClick = onSincronizar, modifier = Modifier.weight(1f)) {
                Text("Sincronizar ahora")
            }
        }
    }
}

// Botón con el ícono y el nombre de la pantalla. Los principales usan color sólido; el resto, tonal.
@Composable
private fun BotonPantalla(
    pantalla: Pantalla,
    modifier: Modifier,
    principal: Boolean = false,
    onClick: () -> Unit
) {
    val contenido: @Composable () -> Unit = {
        Icon(imageVector = pantalla.icono, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(pantalla.titulo)
    }
    if (principal) {
        Button(onClick = onClick, modifier = modifier) { contenido() }
    } else {
        FilledTonalButton(onClick = onClick, modifier = modifier) { contenido() }
    }
}

@Composable
private fun ContenidoResumen(resumen: ResumenPizzeria) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaDato(
                modifier = Modifier.weight(1f),
                icono = Icons.Default.Person,
                valor = resumen.totalClientes.toString(),
                titulo = "Clientes"
            )
            TarjetaDato(
                modifier = Modifier.weight(1f),
                icono = Icons.AutoMirrored.Filled.List,
                valor = resumen.totalPedidos.toString(),
                titulo = "Pedidos"
            )
            TarjetaDato(
                modifier = Modifier.weight(1f),
                icono = Icons.Default.Refresh,
                valor = resumen.pedidosEnCurso.toString(),
                titulo = "En curso"
            )
        }
        Text(text = resumen.mensaje, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun TarjetaDato(
    modifier: Modifier,
    icono: ImageVector,
    valor: String,
    titulo: String
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(imageVector = icono, contentDescription = null)
            Text(text = valor, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(text = titulo, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PantallaInicioPreview() {
    PizzeriaTheme {
        PantallaInicio(
            resumen = ResumenPizzeria(totalClientes = 3, totalPedidos = 5, pedidosEnCurso = 2, ultimoCliente = "Camila Soto"),
            cargando = false,
            onNavegar = {},
            onSincronizar = {},
            onActualizar = {}
        )
    }
}
