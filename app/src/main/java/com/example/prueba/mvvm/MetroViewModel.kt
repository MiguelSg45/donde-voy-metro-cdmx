package com.example.prueba.mvvm

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.prueba.model.Coordenada
import com.example.prueba.model.Estacion
import com.example.prueba.model.Lugar
import com.example.prueba.model.LugaresDataSource
import com.example.prueba.model.LugaresRepository
import com.example.prueba.model.MetroModel
import com.example.prueba.model.ReporteRepository
import com.example.prueba.model.ReportesDataSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Evento de una sola vez (mensajes, diálogos): se entrega una vez y no se repite al rotar la pantalla. */
class Evento<out T>(private val contenido: T) {
    private var consumido = false

    fun obtenerSiNoConsumido(): T? {
        if (consumido) return null
        consumido = true
        return contenido
    }
}

data class Mensaje(val texto: String, val largo: Boolean = false)
data class Informacion(val titulo: String, val mensaje: String)
data class SelectorReporte(val estaciones: List<String>, val niveles: List<String>)
data class Notificacion(val titulo: String, val mensaje: String)

/**
 * MVVM: el ViewModel guarda el estado y expone LiveData.
 * La Activity solo observa esos datos y reenvía los clics.
 * Recibe sus repositorios por constructor (inyección) para poder probarse con simulados.
 */
class MetroViewModel(
    private val model: MetroModel,
    private val lugaresRepository: LugaresDataSource,
    private val reporteRepository: ReportesDataSource
) : ViewModel() {

    // ---------- Estado (sobrevive a la rotación) ----------
    val lineas = model.lineas
    val afluencia: String = model.nivelAfluencia()

    private val _ruta = MutableLiveData<List<Estacion>>(emptyList())
    val ruta: LiveData<List<Estacion>> = _ruta

    private val _lugares = MutableLiveData<List<Lugar>>(emptyList())
    val lugares: LiveData<List<Lugar>> = _lugares

    // ---------- Eventos de una sola vez ----------
    private val _mensaje = MutableLiveData<Evento<Mensaje>>()
    val mensaje: LiveData<Evento<Mensaje>> = _mensaje

    private val _centrarEn = MutableLiveData<Evento<Coordenada>>()
    val centrarEn: LiveData<Evento<Coordenada>> = _centrarEn

    private val _selectorRuta = MutableLiveData<Evento<List<String>>>()
    val selectorRuta: LiveData<Evento<List<String>>> = _selectorRuta

    private val _selectorReporte = MutableLiveData<Evento<SelectorReporte>>()
    val selectorReporte: LiveData<Evento<SelectorReporte>> = _selectorReporte

    private val _informacion = MutableLiveData<Evento<Informacion>>()
    val informacion: LiveData<Evento<Informacion>> = _informacion

    private val _notificacion = MutableLiveData<Evento<Notificacion>>()
    val notificacion: LiveData<Evento<Notificacion>> = _notificacion

    init {
        // Al abrir el mapa se reintentan los reportes que quedaron sin enviar
        viewModelScope.launch {
            try {
                reporteRepository.sincronizarPendientes()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Se reintentará la próxima vez
            }
        }
    }

    // ---------- Acciones que dispara la vista ----------

    fun onMiUbicacionClicked(ubicacion: Coordenada?) {
        if (ubicacion == null) {
            avisar("Buscando ubicación...")
        } else {
            _centrarEn.value = Evento(ubicacion)
        }
    }

    fun onCercanaClicked(ubicacion: Coordenada?) {
        val texto = if (ubicacion == null) {
            "Sin ubicación"
        } else {
            model.estacionMasCercana(ubicacion)
                ?.let { "${it.nombre} (${it.textoDistancia})" }
                ?: "No encontrada"
        }
        avisar("Más cercana: $texto", largo = true)
    }

    fun onRutaClicked() {
        _selectorRuta.value = Evento(model.nombresEstaciones)
    }

    fun onRutaCalculada(origen: String, destino: String) {
        if (origen == destino) {
            avisar("Origen y destino son la misma estación")
            return
        }
        val resultado = model.buscarRuta(origen, destino)
        if (resultado.isEmpty()) {
            avisar("No se encontró ruta")
        } else {
            _ruta.value = model.rutaComoEstaciones(resultado)
            avisar(
                "Ruta: ${resultado.size - 1} estaciones\n${resultado.first()} → ${resultado.last()}",
                largo = true
            )
            _notificacion.value = Evento(Notificacion("🗺️ Ruta calculada", "$origen → $destino"))
        }
    }

    fun onReporteClicked() {
        _selectorReporte.value = Evento(
            SelectorReporte(model.nombresEstaciones, MetroModel.NIVELES_AFLUENCIA)
        )
    }

    fun onReporteEnviado(estacion: String, nivel: String) {
        viewModelScope.launch {
            try {
                val resultado = reporteRepository.enviar(estacion, nivel)
                avisar(resultado.mensaje, largo = true)
                val (titulo, texto) = resultado.notificacion(estacion, nivel)
                _notificacion.value = Evento(Notificacion(titulo, texto))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                avisar("❌ Error al guardar el reporte")
            }
        }
    }

    fun onInfoClicked() {
        _informacion.value = Evento(Informacion("ℹ️ Metro CDMX", model.textoInfo()))
    }

    fun onLugaresClicked(ubicacion: Coordenada?) {
        if (ubicacion == null) {
            avisar("Activa tu ubicación primero")
            return
        }
        avisar("Buscando lugares cercanos...")
        viewModelScope.launch {
            try {
                val resultado = lugaresRepository.buscarCercanos(ubicacion)
                _lugares.value = resultado.lugares
                avisar(resultado.mensaje, largo = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                avisar("❌ Error: ${e.message}")
            }
        }
    }

    private fun avisar(texto: String, largo: Boolean = false) {
        _mensaje.value = Evento(Mensaje(texto, largo))
    }
}

/** Crea el ViewModel con sus dependencias reales (el ViewModel no guarda el Context de la Activity). */
class MetroViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        MetroViewModel(
            MetroModel(),
            LugaresRepository(appContext),
            ReporteRepository(appContext)
        ) as T
}
