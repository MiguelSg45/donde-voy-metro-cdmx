package com.example.prueba.model

import android.content.Context
import android.content.SharedPreferences

/**
 * Preferencias de usuario con SharedPreferences (archivo metro_cdmx_prefs).
 * Guarda la última versión (MVC, MVP o MVVM) que abrió la persona.
 * Los datos estructurados (lugares, reportes) viven en Room, no aquí.
 */
class PreferenciasRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun guardarUltimaVista(vista: String) {
        prefs.edit().putString(KEY_ULTIMA_VISTA, vista).apply()
    }

    fun obtenerUltimaVista(): String? = prefs.getString(KEY_ULTIMA_VISTA, null)

    companion object {
        private const val PREFS_NAME = "metro_cdmx_prefs"
        private const val KEY_ULTIMA_VISTA = "key_ultima_vista"
    }
}
