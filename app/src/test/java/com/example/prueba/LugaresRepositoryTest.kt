package com.example.prueba

import com.example.prueba.model.Coordenada
import com.example.prueba.model.Lugar
import com.example.prueba.model.LugaresRepository
import com.example.prueba.testing.FakeLugarDao
import com.example.prueba.testing.FakeOverpass
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Estrategia Offline-First / SSOT de lugares, incluida la prueba en Modo Avión. */
class LugaresRepositoryTest {

    private val zocalo = Coordenada(19.4326, -99.1332)
    private val lejos = Coordenada(19.30, -99.30)
    private val cafe = Lugar("Café Centro", "cafe", 19.4327, -99.1331, id = 11)
    private val bano = Lugar("Sanitarios", "toilets", 19.4325, -99.1335, id = 12)

    private lateinit var dao: FakeLugarDao
    private lateinit var red: FakeOverpass
    private var ahora = 1_000_000L
    private lateinit var repo: LugaresRepository

    @Before
    fun setUp() {
        dao = FakeLugarDao()
        red = FakeOverpass(listOf(cafe, bano))
        repo = LugaresRepository(dao, red) { ahora }
    }

    @Test
    fun conInternetDevuelveLugaresYLosGuardaEnLaBase() = runBlocking {
        val r = repo.buscarCercanos(zocalo)
        assertFalse(r.esOffline)
        assertEquals(2, r.lugares.size)
        assertEquals(2, dao.filas.size)
    }

    @Test
    fun enModoAvionConCachePorZonaMuestraLoGuardado() = runBlocking {
        repo.buscarCercanos(zocalo) // primero con internet
        red.sinRed = true // Modo Avión
        val r = repo.buscarCercanos(zocalo)
        assertTrue(r.esOffline)
        assertEquals(setOf("Café Centro", "Sanitarios"), r.lugares.map { it.nombre }.toSet())
    }

    @Test
    fun enModoAvionSinCacheNoInventaLugares() = runBlocking {
        red.sinRed = true
        val r = repo.buscarCercanos(zocalo)
        assertTrue(r.esOffline)
        assertTrue(r.lugares.isEmpty())
        assertTrue(r.mensaje.contains("Sin conexión"))
    }

    @Test
    fun laCacheDeUnaZonaNoSeMuestraEnOtraZona() = runBlocking {
        repo.buscarCercanos(zocalo)
        red.sinRed = true
        val r = repo.buscarCercanos(lejos)
        assertTrue(r.lugares.isEmpty())
    }

    @Test
    fun unaConsultaNuevaReemplazaLosDatosDeLaZona() = runBlocking {
        repo.buscarCercanos(zocalo)
        red.lugares = listOf(cafe)
        val r = repo.buscarCercanos(zocalo)
        assertEquals(1, r.lugares.size)
        assertEquals(1, dao.filas.size)
    }

    @Test
    fun lugaresConMasDeUnaSemanaCaducan() = runBlocking {
        // Se consulta una zona lejana y se guarda
        red.lugares = listOf(Lugar("Viejo", "cafe", 19.3001, -99.3001, id = 99))
        repo.buscarCercanos(lejos)
        assertEquals(1, dao.filas.size)

        // Pasan 7 días; la siguiente consulta con internet (otra zona) limpia lo caducado
        ahora += LugaresRepository.VIGENCIA_MS + 1
        red.lugares = listOf(cafe)
        repo.buscarCercanos(zocalo)

        assertEquals(listOf("Café Centro"), dao.filas.map { it.nombre })
    }

    @Test
    fun sinBaseLocalConInternetTambienFunciona() = runBlocking {
        val sinBase = LugaresRepository(null as com.example.prueba.data.LugarDao?, red)
        val r = sinBase.buscarCercanos(zocalo)
        assertFalse(r.esOffline)
        assertEquals(2, r.lugares.size)
    }
}
