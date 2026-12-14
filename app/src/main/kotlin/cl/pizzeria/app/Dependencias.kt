package cl.pizzeria.app

import cl.pizzeria.data.PizzeriaRepository

/**
 * Punto único de acceso al repositorio. Las actividades (vía ViewModel), el servicio, el content provider y el
 * broadcast receiver comparten esta misma instancia, así todos ven los mismos pedidos.
 */
object Dependencias {
    val repositorio: PizzeriaRepository by lazy { PizzeriaRepository() }
}
