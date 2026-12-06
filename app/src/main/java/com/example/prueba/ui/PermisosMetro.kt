package com.example.prueba.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.prueba.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Permisos en tiempo de ejecución de las tres versiones:
 * 1. Ubicación (GPS): fina o aproximada. Si se niega, se explica y se ofrece abrir los ajustes.
 * 2. Notificaciones (Android 13+).
 * Se piden en cadena para no encimar los diálogos del sistema. Debe crearse en onCreate.
 */
class PermisosMetro(
    private val activity: ComponentActivity,
    private val alConcederUbicacion: () -> Unit
) {

    private val lanzadorUbicacion = activity.registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        if (resultado.values.any { it }) alConcederUbicacion() else explicarUbicacionDenegada()
        pedirNotificacionesSiHaceFalta()
    }

    private val lanzadorNotificaciones = activity.registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Si se niega, la app sigue funcionando: solo no se muestran notificaciones */ }

    fun iniciar(yaTieneUbicacion: Boolean) {
        if (yaTieneUbicacion) {
            alConcederUbicacion()
            pedirNotificacionesSiHaceFalta()
        } else {
            lanzadorUbicacion.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun pedirNotificacionesSiHaceFalta() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            lanzadorNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun explicarUbicacionDenegada() {
        MaterialAlertDialogBuilder(activity)
            .setTitle(R.string.permiso_ubicacion_titulo)
            .setMessage(R.string.permiso_ubicacion_mensaje)
            .setPositiveButton(R.string.permiso_ir_ajustes) { _, _ ->
                activity.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", activity.packageName, null)
                    }
                )
            }
            .setNegativeButton(R.string.permiso_ahora_no, null)
            .show()
    }
}
