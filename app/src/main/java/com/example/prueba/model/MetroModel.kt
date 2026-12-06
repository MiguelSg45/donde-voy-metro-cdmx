package com.example.prueba.model

import java.util.Calendar
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Modelo del Metro: estaciones, grafo de conexiones, ruta (BFS),
 * estación más cercana, afluencia simulada y horarios.
 * No depende de Android, así que se puede probar con pruebas unitarias.
 */
class MetroModel(val lineas: List<LineaMetro> = MetroData.lineas) {

    /** Todas las estaciones, repetidas por línea (igual que los marcadores del mapa). */
    val estaciones: List<Estacion> = lineas.flatMap { it.estaciones }

    private val porNombre: Map<String, Estacion> = estaciones.associateBy { it.nombre }

    val nombresEstaciones: List<String> = porNombre.keys.sorted()

    private val grafo: Map<String, List<String>> = construirGrafo()

    private fun construirGrafo(): Map<String, List<String>> {
        val g = mutableMapOf<String, MutableList<String>>()
        fun conectar(a: String, b: String) {
            g.getOrPut(a) { mutableListOf() }.add(b)
            g.getOrPut(b) { mutableListOf() }.add(a)
        }
        for (linea in lineas) {
            val nombres = linea.estaciones.map { it.nombre }
            for (i in 0 until nombres.size - 1) conectar(nombres[i], nombres[i + 1])
        }
        return g
    }

    fun estacion(nombre: String): Estacion? = porNombre[nombre]

    /** Ruta con menos paradas entre dos estaciones (búsqueda en anchura). Vacía si no hay ruta. */
    fun buscarRuta(origen: String, destino: String): List<String> {
        if (origen == destino) return listOf(origen)
        val visitadas = mutableSetOf(origen)
        val cola = ArrayDeque<List<String>>()
        cola.add(listOf(origen))
        while (cola.isNotEmpty()) {
            val camino = cola.removeFirst()
            for (vecina in grafo[camino.last()] ?: emptyList()) {
                if (vecina !in visitadas) {
                    val nuevo = camino + vecina
                    if (vecina == destino) return nuevo
                    visitadas.add(vecina)
                    cola.add(nuevo)
                }
            }
        }
        return emptyList()
    }

    fun rutaComoEstaciones(ruta: List<String>): List<Estacion> = ruta.mapNotNull { porNombre[it] }

    fun estacionMasCercana(ubicacion: Coordenada): EstacionCercana? {
        var mejor: Estacion? = null
        var minima = Double.MAX_VALUE
        for (e in estaciones) {
            val d = distanciaMetros(ubicacion.latitud, ubicacion.longitud, e.latitud, e.longitud)
            if (d < minima) {
                minima = d
                mejor = e
            }
        }
        return mejor?.let { EstacionCercana(it.nombre, minima) }
    }

    /** Afluencia simulada según día y hora. */
    fun nivelAfluencia(ahora: Calendar = Calendar.getInstance()): String {
        val hora = ahora.get(Calendar.HOUR_OF_DAY)
        val dia = ahora.get(Calendar.DAY_OF_WEEK)
        val esFinDeSemana = dia == Calendar.SATURDAY || dia == Calendar.SUNDAY
        return when {
            esFinDeSemana -> "\uD83D\uDFE2 Baja"
            hora in 7..9 -> "\uD83D\uDD34 Alta"
            hora in 18..20 -> "\uD83D\uDD34 Alta"
            hora in 10..17 -> "\uD83D\uDFE1 Media"
            else -> "\uD83D\uDFE2 Baja"
        }
    }

    fun estadoServicio(ahora: Calendar = Calendar.getInstance()): EstadoServicio {
        val dia = ahora.get(Calendar.DAY_OF_WEEK)
        val hora = ahora.get(Calendar.HOUR_OF_DAY)
        return when (dia) {
            Calendar.SATURDAY -> EstadoServicio(hora in 6..23, "Sábado: 6:00 - 24:00 hrs")
            Calendar.SUNDAY -> EstadoServicio(hora in 7..23, "Domingo: 7:00 - 24:00 hrs")
            else -> EstadoServicio(hora in 5..23, "Lunes-Viernes: 5:00 - 24:00 hrs")
        }
    }

    fun textoInfo(ahora: Calendar = Calendar.getInstance()): String {
        val estado = estadoServicio(ahora)
        val etiqueta = if (estado.abierto) "\uD83D\uDFE2 Abierto ahora" else "\uD83D\uDD34 Cerrado ahora"
        return listOf(
            etiqueta,
            "",
            "\uD83D\uDCC5 Horarios:",
            "• Lunes a Viernes: 5:00 - 24:00 hrs",
            "• Sábados: 6:00 - 24:00 hrs",
            "• Domingos y Festivos: 7:00 - 24:00 hrs",
            "",
            "\uD83D\uDD50 Hoy: ${estado.horarioHoy}",
            "",
            "\uD83D\uDCB0 Tarifa: \$5.00 MXN",
            "",
            "\uD83D\uDE87 Líneas: 1, 2, 3, 4, 5, 6, 7, 8, 9, 12, A y B"
        ).joinToString("\n")
    }

    /** Distancia entre dos puntos (fórmula de Haversine). */
    private fun distanciaMetros(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val radioTierra = 6378137.0
        val a1 = Math.toRadians(lat1)
        val a2 = Math.toRadians(lat2)
        val dLat = a2 - a1
        val dLon = Math.toRadians(lon2 - lon1)
        val h = sin(dLat / 2) * sin(dLat / 2) + cos(a1) * cos(a2) * sin(dLon / 2) * sin(dLon / 2)
        return radioTierra * 2 * atan2(sqrt(h), sqrt(1 - h))
    }

    companion object {
        val NIVELES_AFLUENCIA = listOf("\uD83D\uDD34 Alta", "\uD83D\uDFE1 Media", "\uD83D\uDFE2 Baja")
    }
}
