package com.example.prueba.mvp

import com.example.prueba.model.Coordenada
import com.example.prueba.model.LugaresDataSource
import com.example.prueba.model.MetroModel
import com.example.prueba.model.ReportesDataSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * MVP: el Presenter recibe los eventos de la vista, consulta el Modelo
 * y le ordena a la vista (por la interfaz MetroView) qué mostrar.
 * No depende de clases de Android, por eso se prueba con JUnit puro.
 */
class MetroPresenter(
    private val view: MetroView,
    private val scope: CoroutineScope,
    private val lugares: LugaresDataSource,
    private val reportes: ReportesDataSource,
    private val model: MetroModel = MetroModel()
) {

    fun onMapaListo() {
        view.mostrarLineas(model.lineas, model.nivelAfluencia())
        scope.launch {
            try {
                reportes.sincronizarPendientes()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Se reintentará la próxima vez
            }
        }
    }

    fun onMiUbicacionSelected(ubicacion: Coordenada?) {
        if (ubicacion == null) {
            view.mostrarMensaje("Buscando ubicación...")
        } else {
            view.centrarEn(ubicacion)
        }
    }

    fun onCercanaSelected(ubicacion: Coordenada?) {
        val texto = if (ubicacion == null) {
            "Sin ubicación"
        } else {
            model.estacionMasCercana(ubicacion)
                ?.let { "${it.nombre} (${it.textoDistancia})" }
                ?: "No encontrada"
        }
        view.mostrarMensaje("Más cercana: $texto", largo = true)
    }

    fun onRutaSelected() {
        view.mostrarSelectorRuta(model.nombresEstaciones)
    }

    fun onRutaCalculada(origen: String, destino: String) {
        if (origen == destino) {
            view.mostrarMensaje("Origen y destino son la misma estación")
            return
        }
        val ruta = model.buscarRuta(origen, destino)
        if (ruta.isEmpty()) {
            view.mostrarMensaje("No se encontró ruta")
        } else {
            view.dibujarRuta(model.rutaComoEstaciones(ruta))
            view.mostrarMensaje(
                "Ruta: ${ruta.size - 1} estaciones\n${ruta.first()} → ${ruta.last()}",
                largo = true
            )
            view.notificar("🗺️ Ruta calculada", "$origen → $destino")
        }
    }

    fun onReporteSelected() {
        view.mostrarSelectorReporte(model.nombresEstaciones, MetroModel.NIVELES_AFLUENCIA)
    }

    fun onReporteEnviado(estacion: String, nivel: String) {
        scope.launch {
            try {
                val resultado = reportes.enviar(estacion, nivel)
                view.mostrarMensaje(resultado.mensaje, largo = true)
                val (titulo, texto) = resultado.notificacion(estacion, nivel)
                view.notificar(titulo, texto)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                view.mostrarMensaje("❌ Error al guardar el reporte")
            }
        }
    }

    fun onInfoSelected() {
        view.mostrarInformacion("ℹ️ Metro CDMX", model.textoInfo())
    }

    fun onLugaresSelected(ubicacion: Coordenada?) {
        if (ubicacion == null) {
            view.mostrarMensaje("Activa tu ubicación primero")
            return
        }
        view.mostrarMensaje("Buscando lugares cercanos...")
        scope.launch {
            try {
                val resultado = lugares.buscarCercanos(ubicacion)
                view.mostrarLugares(resultado.lugares)
                view.mostrarMensaje(resultado.mensaje, largo = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                view.mostrarMensaje("❌ Error: ${e.message}")
            }
        }
    }
}
