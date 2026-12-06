package com.example.prueba

import com.example.prueba.model.Coordenada
import com.example.prueba.model.MetroModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar

/**
 * Pruebas unitarias del modelo del Metro (MetroModel).
 * Verifica la búsqueda de ruta (BFS), la estación más cercana (Haversine),
 * la afluencia por horario y el estado del servicio.
 * Las fechas son fijas: lunes 7, sábado 5 y domingo 6 de diciembre de 2026.
 */
class MetroModelTest {

    private lateinit var model: MetroModel

    @Before
    fun setUp() {
        model = MetroModel()
    }

    private fun fecha(dia: Int, hora: Int): Calendar =
        Calendar.getInstance().apply {
            clear()
            set(2026, Calendar.DECEMBER, dia, hora, 0)
        }

    private val lunes = 7
    private val sabado = 5
    private val domingo = 6

    // ---------- Estaciones y rutas ----------

    @Test
    fun testEstacionesCargadasCorrectamente() {
        assertTrue("Debe contener estaciones", model.estaciones.isNotEmpty())
        assertTrue("Debe contener nombres de estaciones", model.nombresEstaciones.isNotEmpty())
    }

    @Test
    fun testNombresDeEstacionesSinDuplicados() {
        assertEquals(model.nombresEstaciones.size, model.nombresEstaciones.toSet().size)
    }

    @Test
    fun testBuscarRutaBfsMismaEstacion() {
        val ruta = model.buscarRuta("Pino Suárez", "Pino Suárez")
        assertEquals(1, ruta.size)
        assertEquals("Pino Suárez", ruta.first())
    }

    @Test
    fun testBuscarRutaBfsDiferentesEstaciones() {
        val ruta = model.buscarRuta("Pino Suárez", "Zócalo")
        assertTrue("La ruta debe tener al menos 2 estaciones", ruta.size >= 2)
        assertEquals("Pino Suárez", ruta.first())
        assertEquals("Zócalo", ruta.last())
    }

    @Test
    fun testRutaEsLaMasCortaYNoRepiteEstaciones() {
        // Toda la línea 1 es una ruta válida (19 estaciones), el BFS no puede ser más larga
        val ruta = model.buscarRuta("Observatorio", "Pantitlán")
        assertTrue(ruta.size in 2..19)
        assertEquals(ruta.size, ruta.toSet().size)
    }

    @Test
    fun testRutaConEstacionInexistenteDevuelveVacio() {
        assertTrue(model.buscarRuta("Estación Fantasma", "Zócalo").isEmpty())
        assertTrue(model.buscarRuta("Zócalo", "Estación Fantasma").isEmpty())
    }

    @Test
    fun testRutaComoEstacionesConservaElOrden() {
        val nombres = model.buscarRuta("Pino Suárez", "Zócalo")
        val estaciones = model.rutaComoEstaciones(nombres)
        assertEquals(nombres, estaciones.map { it.nombre })
    }

    // ---------- Estación más cercana (GPS) ----------

    @Test
    fun testEstacionMasCercana() {
        val ubicacion = Coordenada(19.4326, -99.1332) // Zócalo
        val cercana = model.estacionMasCercana(ubicacion)
        assertNotNull("Debe encontrar una estación cercana", cercana)
        assertTrue("Distancia debe ser mayor o igual a 0", cercana!!.metros >= 0)
    }

    @Test
    fun testEstacionMasCercanaEnLasCoordenadasDeUnaEstacion() {
        val zocalo = model.estacion("Zócalo")!!
        val cercana = model.estacionMasCercana(Coordenada(zocalo.latitud, zocalo.longitud))!!
        assertEquals("Zócalo", cercana.nombre)
        assertTrue(cercana.metros < 1.0)
    }

    @Test
    fun testTextoDeDistancia() {
        val zocalo = model.estacion("Zócalo")!!
        val muyCerca = model.estacionMasCercana(Coordenada(zocalo.latitud, zocalo.longitud))!!
        assertTrue(muyCerca.textoDistancia.endsWith(" m"))

        // Un punto lejano de la red (Cuernavaca) debe mostrarse en km
        val lejos = model.estacionMasCercana(Coordenada(18.9242, -99.2216))!!
        assertTrue(lejos.textoDistancia.endsWith(" km"))
    }

    // ---------- Afluencia y horarios ----------

    @Test
    fun testNivelAfluenciaFinDeSemana() {
        assertTrue(model.nivelAfluencia(fecha(domingo, 12)).contains("Baja"))
        assertTrue(model.nivelAfluencia(fecha(sabado, 8)).contains("Baja"))
    }

    @Test
    fun testNivelAfluenciaHoraPico() {
        assertTrue(model.nivelAfluencia(fecha(lunes, 8)).contains("Alta"))
        assertTrue(model.nivelAfluencia(fecha(lunes, 19)).contains("Alta"))
    }

    @Test
    fun testNivelAfluenciaMediaYBajaEntreSemana() {
        assertTrue(model.nivelAfluencia(fecha(lunes, 13)).contains("Media"))
        assertTrue(model.nivelAfluencia(fecha(lunes, 22)).contains("Baja"))
    }

    @Test
    fun testEstadoServicioSemana() {
        assertTrue(model.estadoServicio(fecha(lunes, 10)).abierto)
        assertFalse("A las 4 am aún no abre", model.estadoServicio(fecha(lunes, 4)).abierto)
    }

    @Test
    fun testEstadoServicioFinDeSemana() {
        assertFalse(model.estadoServicio(fecha(sabado, 5)).abierto)
        assertTrue(model.estadoServicio(fecha(sabado, 6)).abierto)
        assertFalse(model.estadoServicio(fecha(domingo, 6)).abierto)
        assertTrue(model.estadoServicio(fecha(domingo, 7)).abierto)
    }

    @Test
    fun testTextoInfoFormato() {
        val info = model.textoInfo(fecha(lunes, 10))
        assertTrue("El texto debe contener tarifa", info.contains("Tarifa: \$5.00 MXN"))
        assertTrue("El texto debe contener líneas", info.contains("Líneas:"))
        assertTrue(info.contains("Abierto ahora"))
        assertTrue(model.textoInfo(fecha(lunes, 3)).contains("Cerrado ahora"))
    }
}
