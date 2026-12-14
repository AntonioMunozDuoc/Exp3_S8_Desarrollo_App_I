package cl.pizzeria.app

import android.app.Application
import cl.pizzeria.app.notificaciones.Notificaciones
import cl.pizzeria.app.receptor.ConexionWifiReceiver

// Se ejecuta una vez al crear el proceso: prepara los canales de notificación y registra el receptor de Wi-Fi.
class PizzeriaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Notificaciones.crearCanales(this)
        ConexionWifiReceiver.vigilarWifi(this)
    }
}
