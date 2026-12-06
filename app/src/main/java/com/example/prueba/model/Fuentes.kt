package com.example.prueba.model

/** Resultado de buscar lugares cercanos. */
data class ResultadoLugares(
    val lugares: List<Lugar>,
    val esOffline: Boolean
) {
    /** Mensaje de estado para el usuario (igual en MVC, MVP y MVVM). */
    val mensaje: String
        get() = when {
            !esOffline && lugares.isEmpty() -> "✅ No hay lugares registrados cerca"
            !esOffline -> "✅ ${lugares.size} lugares encontrados"
            lugares.isEmpty() -> "📡 Sin conexión y sin lugares guardados en esta zona"
            else -> "📡 Modo Sin Conexión: ${lugares.size} lugares guardados"
        }
}

/** Qué pasó al reportar afluencia. */
enum class ResultadoReporte(val mensaje: String) {
    /** Firestore confirmó la escritura. */
    ENVIADO("✅ Reporte enviado"),

    /** Sin conexión: quedó en la cola local y se enviará al reconectar. */
    GUARDADO_LOCAL("📡 Guardado en tu dispositivo; se enviará al reconectar");

    fun notificacion(estacion: String, nivel: String): Pair<String, String> = when (this) {
        ENVIADO -> "📢 Reporte de Afluencia" to "Enviado para $estacion ($nivel)"
        GUARDADO_LOCAL -> "📢 Reporte guardado" to "Se enviará al reconectar: $estacion ($nivel)"
    }
}

/** Contrato de la fuente de lugares (permite sustituirla en pruebas). */
interface LugaresDataSource {
    suspend fun buscarCercanos(ubicacion: Coordenada, radioMetros: Int = 500): ResultadoLugares
}

/** Contrato de la fuente de reportes (permite sustituirla en pruebas). */
interface ReportesDataSource {
    suspend fun enviar(estacion: String, nivel: String): ResultadoReporte

    /** Reintenta los reportes que quedaron en la cola local. Devuelve cuántos se confirmaron. */
    suspend fun sincronizarPendientes(): Int
}
