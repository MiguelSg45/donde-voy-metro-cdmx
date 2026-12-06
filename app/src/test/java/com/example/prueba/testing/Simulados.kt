package com.example.prueba.testing

import com.example.prueba.data.LugarDao
import com.example.prueba.data.LugarEntity
import com.example.prueba.data.ReporteDao
import com.example.prueba.data.ReporteEntity
import com.example.prueba.model.Coordenada
import com.example.prueba.model.Estacion
import com.example.prueba.model.LineaMetro
import com.example.prueba.model.Lugar
import com.example.prueba.model.LugaresDataSource
import com.example.prueba.model.OverpassClient
import com.example.prueba.model.ReporteRemoto
import com.example.prueba.model.ReportesDataSource
import com.example.prueba.model.ResultadoLugares
import com.example.prueba.model.ResultadoReporte
import com.example.prueba.mvp.MetroView

/** Dobles de prueba en memoria (sin Android, sin red). */

class FakeLugarDao : LugarDao {
    val filas = mutableListOf<LugarEntity>()

    override suspend fun enZona(minLat: Double, maxLat: Double, minLng: Double, maxLng: Double) =
        filas.filter { it.latitud in minLat..maxLat && it.longitud in minLng..maxLng }

    override suspend fun borrarEnZona(minLat: Double, maxLat: Double, minLng: Double, maxLng: Double) {
        filas.removeAll { it.latitud in minLat..maxLat && it.longitud in minLng..maxLng }
    }

    override suspend fun borrarAnteriores(limite: Long) {
        filas.removeAll { it.consultadoEn < limite }
    }

    override suspend fun insertar(lugares: List<LugarEntity>) {
        lugares.forEach { nuevo ->
            filas.removeAll { it.id == nuevo.id }
            filas.add(nuevo)
        }
    }
}

class FakeReporteDao : ReporteDao {
    val filas = mutableListOf<ReporteEntity>()

    override suspend fun insertar(reporte: ReporteEntity) {
        filas.removeAll { it.id == reporte.id }
        filas.add(reporte)
    }

    override suspend fun pendientes() = filas.filter { !it.sincronizado }.sortedBy { it.timestamp }

    override suspend fun marcarSincronizado(id: String) {
        val i = filas.indexOfFirst { it.id == id }
        if (i >= 0) filas[i] = filas[i].copy(sincronizado = true)
    }
}

/** Cliente Overpass que simula internet (lugares) o Modo Avión (lanza excepción). */
class FakeOverpass(var lugares: List<Lugar> = emptyList(), var sinRed: Boolean = false) : OverpassClient {
    override suspend fun buscar(ubicacion: Coordenada, radioMetros: Int): List<Lugar> {
        if (sinRed) throw java.io.IOException("Modo Avión")
        return lugares
    }
}

/** Firestore simulado: con red confirma al instante; sin red falla. */
class FakeRemoto(var sinRed: Boolean = false) : ReporteRemoto {
    val subidos = mutableListOf<String>()

    override suspend fun subir(id: String, estacion: String, nivel: String, timestamp: Long) {
        if (sinRed) throw java.io.IOException("Modo Avión")
        subidos.add(id)
    }
}

class FakeLugaresDataSource(var resultado: ResultadoLugares = ResultadoLugares(emptyList(), false)) :
    LugaresDataSource {
    var llamadas = 0
    var fallar = false

    override suspend fun buscarCercanos(ubicacion: Coordenada, radioMetros: Int): ResultadoLugares {
        llamadas++
        if (fallar) throw IllegalStateException("fallo simulado")
        return resultado
    }
}

class FakeReportesDataSource(var resultado: ResultadoReporte = ResultadoReporte.ENVIADO) : ReportesDataSource {
    val enviados = mutableListOf<Pair<String, String>>()
    var sincronizaciones = 0
    var fallar = false

    override suspend fun enviar(estacion: String, nivel: String): ResultadoReporte {
        if (fallar) throw IllegalStateException("fallo simulado")
        enviados.add(estacion to nivel)
        return resultado
    }

    override suspend fun sincronizarPendientes(): Int {
        sincronizaciones++
        return 0
    }
}

/** Vista que registra todo lo que el Presenter le ordena. */
class FakeView : MetroView {
    val mensajes = mutableListOf<String>()
    val notificaciones = mutableListOf<Pair<String, String>>()
    var lineasMostradas = 0
    var rutaDibujada: List<Estacion> = emptyList()
    var lugaresMostrados: List<Lugar> = emptyList()
    var centrado: Coordenada? = null
    var selectorRutaAbierto = false
    var selectorReporteAbierto = false
    var informacion: Pair<String, String>? = null

    override fun mostrarLineas(lineas: List<LineaMetro>, afluencia: String) { lineasMostradas = lineas.size }
    override fun dibujarRuta(estaciones: List<Estacion>) { rutaDibujada = estaciones }
    override fun mostrarLugares(lugares: List<Lugar>) { lugaresMostrados = lugares }
    override fun centrarEn(ubicacion: Coordenada) { centrado = ubicacion }
    override fun mostrarSelectorRuta(estaciones: List<String>) { selectorRutaAbierto = true }
    override fun mostrarSelectorReporte(estaciones: List<String>, niveles: List<String>) { selectorReporteAbierto = true }
    override fun mostrarInformacion(titulo: String, mensaje: String) { informacion = titulo to mensaje }
    override fun mostrarMensaje(texto: String, largo: Boolean) { mensajes.add(texto) }
    override fun notificar(titulo: String, mensaje: String) { notificaciones.add(titulo to mensaje) }
}
