package com.example.prueba.ui

import android.app.Activity
import android.content.Intent
import com.example.prueba.model.PreferenciasRepository
import com.example.prueba.mvc.MvcMetroActivity
import com.example.prueba.mvp.MvpMetroActivity
import com.example.prueba.mvvm.MvvmMetroActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Cambia entre las versiones MVC, MVP y MVVM tocando la etiqueta de versión del mapa. */
object SelectorVersion {

    private val versiones: List<Pair<String, Class<out Activity>>> = listOf(
        "MVC" to MvcMetroActivity::class.java,
        "MVP" to MvpMetroActivity::class.java,
        "MVVM" to MvvmMetroActivity::class.java
    )

    fun mostrar(activity: Activity) {
        val opciones = versiones.map { (nombre, clase) ->
            if (clase == activity::class.java) "$nombre  (actual)" else nombre
        }.toTypedArray()

        MaterialAlertDialogBuilder(activity)
            .setTitle("Cambiar de versión")
            .setItems(opciones) { _, posicion ->
                val (nombre, destino) = versiones[posicion]
                if (destino != activity::class.java) {
                    PreferenciasRepository(activity).guardarUltimaVista(nombre)
                    activity.startActivity(Intent(activity, destino))
                    activity.finish()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    /** Clase de Activity para un nombre guardado en las preferencias. */
    fun claseDe(nombre: String): Class<out Activity>? = versiones.firstOrNull { it.first == nombre }?.second
}
