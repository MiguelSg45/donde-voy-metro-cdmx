package com.example.prueba

import com.example.prueba.model.Coordenada
import com.example.prueba.model.Lugar
import com.example.prueba.model.ResultadoLugares
import com.example.prueba.model.ResultadoReporte
import com.example.prueba.mvp.MetroPresenter
import com.example.prueba.testing.FakeLugaresDataSource
import com.example.prueba.testing.FakeReportesDataSource
import com.example.prueba.testing.FakeView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Pruebas del Presenter (MVP): sin emulador, con vista y repositorios simulados. */
class MetroPresenterTest {

    private lateinit var vista: FakeView
    private lateinit var lugares: FakeLugaresDataSource
    private lateinit var reportes: FakeReportesDataSource
    private lateinit var presenter: MetroPresenter

    @Before
    fun setUp() {
        vista = FakeView()
        lugares = FakeLugaresDataSource()
        reportes = FakeReportesDataSource()
        // Unconfined ejecuta las corrutinas de inmediato, sin necesitar el hilo principal
        presenter = MetroPresenter(vista, CoroutineScope(Dispatchers.Unconfined), lugares, reportes)
    }

    @Test
    fun alAbrirElMapaDibujaLas12LineasYSincronizaReportes() {
        presenter.onMapaListo()
        assertEquals(12, vista.lineasMostradas)
        assertEquals(1, reportes.sincronizaciones)
    }

    @Test
    fun ubicacionNulaPideEsperar() {
        presenter.onMiUbicacionSelected(null)
        assertEquals("Buscando ubicación...", vista.mensajes.last())
        assertNull(vista.centrado)
    }

    @Test
    fun ubicacionValidaCentraElMapa() {
        val coordenada = Coordenada(19.43, -99.13)
        presenter.onMiUbicacionSelected(coordenada)
        assertEquals(coordenada, vista.centrado)
    }

    @Test
    fun estacionCercanaSinGpsAvisa() {
        presenter.onCercanaSelected(null)
        assertTrue(vista.mensajes.last().contains("Sin ubicación"))
    }

    @Test
    fun estacionCercanaConGpsDiceElNombre() {
        presenter.onCercanaSelected(Coordenada(19.432482, -99.132246))
        assertTrue(vista.mensajes.last().contains("Zócalo"))
    }

    @Test
    fun rutaValidaDibujaYNotifica() {
        presenter.onRutaCalculada("Pino Suárez", "Zócalo")
        assertTrue(vista.rutaDibujada.size >= 2)
        assertEquals(1, vista.notificaciones.size)
    }

    @Test
    fun rutaConOrigenIgualADestinoNoDibujaNiNotifica() {
        presenter.onRutaCalculada("Zócalo", "Zócalo")
        assertTrue(vista.rutaDibujada.isEmpty())
        assertTrue(vista.notificaciones.isEmpty())
        assertTrue(vista.mensajes.last().contains("misma estación"))
    }

    @Test
    fun rutaInexistenteNoNotifica() {
        presenter.onRutaCalculada("Estación Fantasma", "Zócalo")
        assertEquals("No se encontró ruta", vista.mensajes.last())
        assertTrue(vista.notificaciones.isEmpty())
    }

    @Test
    fun reporteEnviadoNotificaConfirmacion() {
        presenter.onReporteEnviado("Pino Suárez", "🔴 Alta")
        assertEquals(listOf("Pino Suárez" to "🔴 Alta"), reportes.enviados)
        assertEquals(ResultadoReporte.ENVIADO.mensaje, vista.mensajes.last())
        assertEquals(1, vista.notificaciones.size)
    }

    @Test
    fun reporteSinConexionAvisaQueSeGuardoLocalmente() {
        reportes.resultado = ResultadoReporte.GUARDADO_LOCAL
        presenter.onReporteEnviado("Pino Suárez", "🔴 Alta")
        assertTrue(vista.mensajes.last().contains("se enviará al reconectar"))
    }

    @Test
    fun reporteConFalloMuestraError() {
        reportes.fallar = true
        presenter.onReporteEnviado("Pino Suárez", "🔴 Alta")
        assertTrue(vista.mensajes.last().startsWith("❌"))
        assertTrue(vista.notificaciones.isEmpty())
    }

    @Test
    fun lugaresSinUbicacionNoConsultaLaRed() {
        presenter.onLugaresSelected(null)
        assertEquals(0, lugares.llamadas)
        assertEquals("Activa tu ubicación primero", vista.mensajes.last())
    }

    @Test
    fun lugaresEnModoAvionMuestraLosGuardados() {
        val guardados = listOf(Lugar("Café Centro", "cafe", 19.43, -99.13, 1))
        lugares.resultado = ResultadoLugares(guardados, esOffline = true)
        presenter.onLugaresSelected(Coordenada(19.43, -99.13))
        assertEquals(guardados, vista.lugaresMostrados)
        assertTrue(vista.mensajes.last().contains("Modo Sin Conexión"))
    }

    @Test
    fun lugaresConFalloMuestraError() {
        lugares.fallar = true
        presenter.onLugaresSelected(Coordenada(19.43, -99.13))
        assertTrue(vista.mensajes.last().startsWith("❌"))
    }

    @Test
    fun infoYSelectoresAbrenSusDialogos() {
        presenter.onInfoSelected()
        presenter.onRutaSelected()
        presenter.onReporteSelected()
        assertTrue(vista.informacion!!.second.contains("Tarifa"))
        assertTrue(vista.selectorRutaAbierto)
        assertTrue(vista.selectorReporteAbierto)
    }
}
