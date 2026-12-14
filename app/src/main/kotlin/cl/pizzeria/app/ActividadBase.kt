package cl.pizzeria.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import cl.pizzeria.app.ui.theme.PizzeriaTheme
import cl.pizzeria.app.viewmodel.PizzeriaViewModel

/**
 * Base de todas las actividades: prepara el tema Material 3 y el ViewModel, y refresca los datos cada vez que
 * la pantalla vuelve a mostrarse (otra actividad, el servicio o el receptor pudieron cambiarlos).
 */
abstract class ActividadBase : ComponentActivity() {

    protected val viewModel: PizzeriaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaTheme {
                Contenido()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        alMostrarse()
    }

    // Las pantallas secundarias solo recargan las listas; la principal también regenera el resumen.
    protected open fun alMostrarse() {
        viewModel.cargarDatos()
    }

    @Composable
    protected abstract fun Contenido()
}
