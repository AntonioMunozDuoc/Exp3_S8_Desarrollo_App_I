package cl.pizzeria.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import cl.pizzeria.app.receptor.ConexionWifiReceiver
import cl.pizzeria.app.ui.MarcoPantalla
import cl.pizzeria.app.ui.Pantalla
import cl.pizzeria.app.ui.PantallaInicio
import cl.pizzeria.app.ui.abrirPantalla
import cl.pizzeria.app.viewmodel.EstadoCarga

// Pantalla principal (launcher): logotipo, resumen y botones hacia las demás actividades.
class MainActivity : ActividadBase() {

    override fun alMostrarse() {
        viewModel.cargarResumen()
    }

    @Composable
    override fun Contenido() {
        val context = LocalContext.current
        val estadoCarga by viewModel.estadoCarga.observeAsState(EstadoCarga())
        val resumen by viewModel.resumen.observeAsState()

        // Android 13+ pide permiso para mostrar notificaciones (avisos a clientes y sincronización).
        val solicitarPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
        LaunchedEffect(Unit) {
            val sinPermiso = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            if (sinPermiso) solicitarPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        MarcoPantalla(pantalla = Pantalla.INICIO, viewModel = viewModel) {
            PantallaInicio(
                resumen = resumen,
                cargando = estadoCarga.cargando,
                onNavegar = { destino -> abrirPantalla(context, destino) },
                onSincronizar = { ConexionWifiReceiver.enviarSincronizacion(context) },
                onActualizar = { viewModel.cargarResumen() }
            )
        }
    }
}
