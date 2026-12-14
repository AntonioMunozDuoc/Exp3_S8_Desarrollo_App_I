package cl.pizzeria.app.ui

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import cl.pizzeria.app.viewmodel.EstadoCarga
import cl.pizzeria.app.viewmodel.PizzeriaViewModel

// Duración del Fade In con que aparece el contenido de cada pantalla (milisegundos).
const val DURACION_FADE_IN_MS = 600

/**
 * Estructura común de todas las actividades (Material 3): barra superior con botón Volver y menú desplegable,
 * indicador de progreso, avisos (Snackbar) y contenido con Fade In. Cada Activity solo aporta su [contenido].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarcoPantalla(
    pantalla: Pantalla,
    viewModel: PizzeriaViewModel,
    contenido: @Composable () -> Unit
) {
    val context = LocalContext.current
    val estadoCarga by viewModel.estadoCarga.observeAsState(EstadoCarga())
    val aviso by viewModel.aviso.observeAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Parte oculto (false) y pasa a visible (true) en la primera composición: dispara el Fade In.
    val visibilidad = remember { MutableTransitionState(false).apply { targetState = true } }

    // Avisos puntuales (cliente guardado, pedido registrado, etc.).
    LaunchedEffect(aviso) {
        aviso?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.avisoMostrado()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = pantalla.titulo) },
                navigationIcon = {
                    if (pantalla != Pantalla.INICIO) {
                        IconButton(onClick = { (context as? Activity)?.finish() }) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
                actions = {
                    MenuPrincipal(
                        pantallaActual = pantalla,
                        onSeleccionar = { destino -> navegarDesdeMenu(context, pantalla, destino) }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingInterno ->
        Column(modifier = Modifier.padding(paddingInterno)) {
            IndicadorProgreso(estado = estadoCarga)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .imePadding()
            ) {
                ContenidoConFadeIn(visibilidad = visibilidad) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        contenido()
                    }
                }
            }
        }
    }
}

// Va en una función aparte para que Kotlin no use la versión de AnimatedVisibility de ColumnScope.
@Composable
private fun ContenidoConFadeIn(
    visibilidad: MutableTransitionState<Boolean>,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visibleState = visibilidad,
        enter = fadeIn(animationSpec = tween(durationMillis = DURACION_FADE_IN_MS)),
        modifier = Modifier.fillMaxSize()
    ) {
        content()
    }
}
