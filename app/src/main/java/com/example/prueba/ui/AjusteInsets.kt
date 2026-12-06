package com.example.prueba.ui

import android.app.Activity
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Diseño responsivo: en vez de márgenes fijos, separa los controles de la barra de estado,
 * la barra de navegación y los recortes de pantalla (notch) usando WindowInsets.
 */
object AjusteInsets {

    fun aplicar(activity: Activity, raiz: View, barraSuperior: View, panelInferior: View) {
        WindowCompat.setDecorFitsSystemWindows(activity.window, false)

        val topBase = barraSuperior.paddingTop
        val bottomBase = panelInferior.paddingBottom
        val leftTop = barraSuperior.paddingLeft
        val rightTop = barraSuperior.paddingRight
        val leftBottom = panelInferior.paddingLeft
        val rightBottom = panelInferior.paddingRight

        ViewCompat.setOnApplyWindowInsetsListener(raiz) { _, insets ->
            val b = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            barraSuperior.setPadding(leftTop + b.left, topBase + b.top, rightTop + b.right, barraSuperior.paddingBottom)
            panelInferior.setPadding(leftBottom + b.left, panelInferior.paddingTop, rightBottom + b.right, bottomBase + b.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(raiz)
    }
}
