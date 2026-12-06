package com.example.prueba.model

import android.content.Context
import com.example.prueba.data.AppDatabase
import com.example.prueba.data.ReporteDao
import com.example.prueba.data.ReporteEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Destino remoto de los reportes. La función termina cuando el servidor confirma la escritura. */
interface ReporteRemoto {
    suspend fun subir(id: String, estacion: String, nivel: String, timestamp: Long)
}

/** Implementación con Cloud Firestore (colección afluencia_reportes). */
class FirestoreReporteRemoto : ReporteRemoto {
    override suspend fun subir(id: String, estacion: String, nivel: String, timestamp: Long) =
        suspendCancellableCoroutine<Unit> { continuacion ->
            val datos = hashMapOf(
                "estacion" to estacion,
                "nivel" to nivel,
                "timestamp" to timestamp
            )
            // document(id).set(): reintentar el mismo reporte no crea duplicados
            FirebaseFirestore.getInstance()
                .collection("afluencia_reportes")
                .document(id)
                .set(datos)
                .addOnSuccessListener { if (continuacion.isActive) continuacion.resume(Unit) }
                .addOnFailureListener { if (continuacion.isActive) continuacion.resumeWithException(it) }
        }
}

/**
 * Repositorio de reportes de afluencia con estrategia Offline-First.
 *
 * 1. El reporte se guarda SIEMPRE primero en la base local (Room, reporte_pendiente).
 * 2. Se intenta subir a Firestore y se espera la confirmación hasta [esperaMs].
 * 3. Si no hay conexión, el usuario recibe de inmediato "guardado localmente" y el reporte
 *    se reintenta al abrir el mapa (sincronizarPendientes).
 */
class ReporteRepository(
    private val dao: ReporteDao? = null,
    private val remoto: ReporteRemoto = FirestoreReporteRemoto(),
    private val reloj: () -> Long = { System.currentTimeMillis() },
    private val generarId: () -> String = { UUID.randomUUID().toString() },
    private val esperaMs: Long = 5000
) : ReportesDataSource {

    constructor(context: Context) : this(AppDatabase.obtener(context).reporteDao())

    override suspend fun enviar(estacion: String, nivel: String): ResultadoReporte {
        val reporte = ReporteEntity(
            id = generarId(),
            estacion = estacion,
            nivel = nivel,
            timestamp = reloj(),
            sincronizado = false
        )
        dao?.insertar(reporte)
        val confirmado = withTimeoutOrNull(esperaMs) { subirYMarcar(reporte) } == true
        return if (confirmado) ResultadoReporte.ENVIADO else ResultadoReporte.GUARDADO_LOCAL
    }

    override suspend fun sincronizarPendientes(): Int {
        val pendientes = dao?.pendientes() ?: return 0
        var confirmados = 0
        for (reporte in pendientes) {
            val ok = withTimeoutOrNull(esperaMs) { subirYMarcar(reporte) } == true
            if (!ok) break // sin red: no tiene caso intentar con el resto
            confirmados++
        }
        return confirmados
    }

    private suspend fun subirYMarcar(r: ReporteEntity): Boolean =
        try {
            remoto.subir(r.id, r.estacion, r.nivel, r.timestamp)
            dao?.marcarSincronizado(r.id)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
}
