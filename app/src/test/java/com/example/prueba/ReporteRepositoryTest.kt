package com.example.prueba

import com.example.prueba.model.ReporteRepository
import com.example.prueba.model.ResultadoReporte
import com.example.prueba.testing.FakeReporteDao
import com.example.prueba.testing.FakeRemoto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Reportes de afluencia: siempre se guardan localmente y se sincronizan al reconectar. */
class ReporteRepositoryTest {

    private lateinit var dao: FakeReporteDao
    private lateinit var remoto: FakeRemoto
    private var contador = 0
    private lateinit var repo: ReporteRepository

    @Before
    fun setUp() {
        dao = FakeReporteDao()
        remoto = FakeRemoto()
        repo = ReporteRepository(dao, remoto, { 1_000L }, { "r${++contador}" }, esperaMs = 1000)
    }

    @Test
    fun conInternetSeEnviaYQuedaSincronizado() = runBlocking {
        assertEquals(ResultadoReporte.ENVIADO, repo.enviar("Pino Suárez", "🔴 Alta"))
        assertEquals(listOf("r1"), remoto.subidos)
        assertTrue(dao.filas.single().sincronizado)
    }

    @Test
    fun enModoAvionSeGuardaLocalmenteSinPerderElReporte() = runBlocking {
        remoto.sinRed = true
        assertEquals(ResultadoReporte.GUARDADO_LOCAL, repo.enviar("Pino Suárez", "🔴 Alta"))
        assertTrue(remoto.subidos.isEmpty())
        assertEquals(1, dao.pendientes().size)
    }

    @Test
    fun alReconectarSeSincronizanLosPendientes() = runBlocking {
        remoto.sinRed = true
        repo.enviar("Pino Suárez", "🔴 Alta")
        repo.enviar("Zócalo", "🟢 Baja")
        assertEquals(2, dao.pendientes().size)

        remoto.sinRed = false // se desactiva el Modo Avión
        assertEquals(2, repo.sincronizarPendientes())
        assertTrue(dao.pendientes().isEmpty())
        assertEquals(listOf("r1", "r2"), remoto.subidos)
    }

    @Test
    fun sinConexionLaSincronizacionNoConfirmaNada() = runBlocking {
        remoto.sinRed = true
        repo.enviar("Pino Suárez", "🔴 Alta")
        assertEquals(0, repo.sincronizarPendientes())
        assertEquals(1, dao.pendientes().size)
    }

    @Test
    fun sinPendientesNoHaceNada() = runBlocking {
        assertEquals(0, repo.sincronizarPendientes())
    }
}
