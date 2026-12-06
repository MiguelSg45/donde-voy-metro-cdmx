package com.example.prueba

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.prueba.model.Coordenada
import com.example.prueba.model.Lugar
import com.example.prueba.model.MetroModel
import com.example.prueba.model.ResultadoLugares
import com.example.prueba.model.ResultadoReporte
import com.example.prueba.mvvm.MetroViewModel
import com.example.prueba.testing.FakeLugaresDataSource
import com.example.prueba.testing.FakeReportesDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Pruebas del ViewModel (MVVM): estado en LiveData y eventos de una sola vez. */
@OptIn(ExperimentalCoroutinesApi::class)
class MetroViewModelTest {

    @get:Rule
    val reglaLiveData = InstantTaskExecutorRule()

    private lateinit var lugares: FakeLugaresDataSource
    private lateinit var reportes: FakeReportesDataSource
    private lateinit var viewModel: MetroViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        lugares = FakeLugaresDataSource()
        reportes = FakeReportesDataSource()
        viewModel = MetroViewModel(MetroModel(), lugares, reportes)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun alCrearseSincronizaLosReportesPendientes() {
        assertEquals(1, reportes.sincronizaciones)
    }

    @Test
    fun rutaValidaActualizaElEstadoYEmiteNotificacion() {
        viewModel.onRutaCalculada("Pino Suárez", "Zócalo")
        assertTrue(viewModel.ruta.value!!.size >= 2)
        assertTrue(viewModel.notificacion.value!!.obtenerSiNoConsumido()!!.titulo.contains("Ruta"))
    }

    @Test
    fun rutaConOrigenIgualADestinoNoCambiaElEstado() {
        viewModel.onRutaCalculada("Zócalo", "Zócalo")
        assertTrue(viewModel.ruta.value!!.isEmpty())
        assertTrue(viewModel.mensaje.value!!.obtenerSiNoConsumido()!!.texto.contains("misma estación"))
    }

    @Test
    fun unEventoSeEntregaUnaSolaVez() {
        viewModel.onInfoClicked()
        val evento = viewModel.informacion.value!!
        assertTrue(evento.obtenerSiNoConsumido()!!.mensaje.contains("Tarifa"))
        // Al rotar la pantalla el Observer recibe el mismo evento: ya no debe repetirse
        assertNull(evento.obtenerSiNoConsumido())
    }

    @Test
    fun lugaresEnModoAvionActualizanElEstadoConLosGuardados() {
        val guardados = listOf(Lugar("Café Centro", "cafe", 19.43, -99.13, 1))
        lugares.resultado = ResultadoLugares(guardados, esOffline = true)
        viewModel.onLugaresClicked(Coordenada(19.43, -99.13))
        assertEquals(guardados, viewModel.lugares.value)
        assertTrue(viewModel.mensaje.value!!.obtenerSiNoConsumido()!!.texto.contains("Modo Sin Conexión"))
    }

    @Test
    fun lugaresSinUbicacionNoConsultanLaRed() {
        viewModel.onLugaresClicked(null)
        assertEquals(0, lugares.llamadas)
    }

    @Test
    fun reporteSinConexionSeGuardaLocalmente() {
        reportes.resultado = ResultadoReporte.GUARDADO_LOCAL
        viewModel.onReporteEnviado("Pino Suárez", "🔴 Alta")
        assertTrue(viewModel.mensaje.value!!.obtenerSiNoConsumido()!!.texto.contains("se enviará al reconectar"))
        assertEquals(1, reportes.enviados.size)
    }

    @Test
    fun reporteConFalloMuestraError() {
        reportes.fallar = true
        viewModel.onReporteEnviado("Pino Suárez", "🔴 Alta")
        assertTrue(viewModel.mensaje.value!!.obtenerSiNoConsumido()!!.texto.startsWith("❌"))
    }
}
