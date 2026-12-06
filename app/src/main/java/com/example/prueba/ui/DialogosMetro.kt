package com.example.prueba.ui

import android.content.Context
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Diálogos compartidos por las tres versiones (MVC, MVP y MVVM), con Material Design. */
object DialogosMetro {

    fun seleccionarRuta(
        context: Context,
        estaciones: List<String>,
        alCalcular: (origen: String, destino: String) -> Unit
    ) {
        val (layout, spOrigen, spDestino) =
            crearSelectores(context, "Origen:", estaciones, "Destino:", estaciones)

        MaterialAlertDialogBuilder(context)
            .setTitle("Calcular ruta")
            .setView(layout)
            .setPositiveButton("Calcular") { _, _ ->
                alCalcular(spOrigen.selectedItem.toString(), spDestino.selectedItem.toString())
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    fun seleccionarReporte(
        context: Context,
        estaciones: List<String>,
        niveles: List<String>,
        alEnviar: (estacion: String, nivel: String) -> Unit
    ) {
        val (layout, spEstacion, spNivel) =
            crearSelectores(context, "Estación:", estaciones, "Nivel de afluencia:", niveles)

        MaterialAlertDialogBuilder(context)
            .setTitle("Reportar afluencia")
            .setView(layout)
            .setPositiveButton("Enviar") { _, _ ->
                alEnviar(spEstacion.selectedItem.toString(), spNivel.selectedItem.toString())
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    fun informacion(context: Context, titulo: String, mensaje: String) {
        MaterialAlertDialogBuilder(context)
            .setTitle(titulo)
            .setMessage(mensaje)
            .setPositiveButton("Cerrar", null)
            .show()
    }

    private fun dp(context: Context, valor: Int): Int =
        (valor * context.resources.displayMetrics.density).toInt()

    private fun crearSelectores(
        context: Context,
        etiqueta1: String,
        opciones1: List<String>,
        etiqueta2: String,
        opciones2: List<String>
    ): Triple<LinearLayout, Spinner, Spinner> {
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 24), dp(context, 8), dp(context, 24), dp(context, 8))
        }
        val spinner1 = crearSpinner(context, opciones1, etiqueta1)
        val spinner2 = crearSpinner(context, opciones2, etiqueta2)

        layout.addView(TextView(context).apply { text = etiqueta1 })
        layout.addView(spinner1)
        layout.addView(TextView(context).apply { text = etiqueta2 })
        layout.addView(spinner2)
        return Triple(layout, spinner1, spinner2)
    }

    private fun crearSpinner(context: Context, opciones: List<String>, descripcion: String): Spinner =
        Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, opciones)
            contentDescription = descripcion
            minimumHeight = dp(context, 48)
        }
}
