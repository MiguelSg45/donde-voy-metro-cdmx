package com.example.prueba

import com.example.prueba.model.Lugar
import com.example.prueba.model.ResultadoLugares
import com.example.prueba.model.ResultadoReporte
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultadoTest {

    private val lugar = Lugar("Café", "cafe", 19.0, -99.0)

    @Test
    fun mensajesDeLugaresSegunConexion() {
        assertTrue(ResultadoLugares(listOf(lugar), false).mensaje.startsWith("✅"))
        assertTrue(ResultadoLugares(listOf(lugar), true).mensaje.contains("Modo Sin Conexión"))
        assertTrue(ResultadoLugares(emptyList(), true).mensaje.contains("Sin conexión"))
    }

    @Test
    fun emojiDelLugarSegunSuTipo() {
        assertEquals("☕", Lugar("Café", "cafe", 0.0, 0.0).emoji)
        assertEquals("🚻", Lugar("WC", "toilets", 0.0, 0.0).emoji)
    }

    @Test
    fun notificacionDeReporteDistingueEnviadoDeGuardado() {
        val (t1, _) = ResultadoReporte.ENVIADO.notificacion("Zócalo", "Alta")
        val (t2, m2) = ResultadoReporte.GUARDADO_LOCAL.notificacion("Zócalo", "Alta")
        assertTrue(t1.contains("Afluencia"))
        assertTrue(t2.contains("guardado"))
        assertTrue(m2.contains("reconectar"))
    }
}
