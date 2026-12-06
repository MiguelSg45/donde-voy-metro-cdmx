package com.example.prueba.model

import android.content.Context
import com.example.prueba.data.AppDatabase
import com.example.prueba.data.LugarDao
import com.example.prueba.data.LugarEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos

/**
 * Repositorio de lugares con estrategia Offline-First / SSOT.
 *
 * La base local (Room, tabla lugar_cache) es la única fuente de verdad que lee la interfaz:
 * 1. Con conexión: se consulta Overpass, se reemplaza la zona en la base y se lee de la base.
 * 2. Sin conexión (Modo Avión): se lee de la base lo que se guardó antes para esa zona.
 * No se inventan lugares: si no hay datos guardados, la lista queda vacía.
 */
class LugaresRepository(
    private val dao: LugarDao? = null,
    private val cliente: OverpassClient = OverpassHttpClient(),
    private val reloj: () -> Long = { System.currentTimeMillis() }
) : LugaresDataSource {

    constructor(context: Context?) : this(context?.let { AppDatabase.obtener(it).lugarDao() })

    override suspend fun buscarCercanos(ubicacion: Coordenada, radioMetros: Int): ResultadoLugares =
        withContext(Dispatchers.IO) {
            val zona = Zona.alrededorDe(ubicacion, radioMetros)
            try {
                val remotos = cliente.buscar(ubicacion, radioMetros)
                if (dao == null) {
                    ResultadoLugares(remotos, esOffline = false)
                } else if (remotos.isEmpty()) {
                    ResultadoLugares(emptyList(), esOffline = false)
                } else {
                    val ahora = reloj()
                    dao.borrarAnteriores(ahora - VIGENCIA_MS)
                    dao.borrarEnZona(zona.minLat, zona.maxLat, zona.minLng, zona.maxLng)
                    dao.insertar(remotos.map { it.aEntidad(ahora) })
                    ResultadoLugares(leerZona(dao, zona), esOffline = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val guardados = dao?.let { leerZona(it, zona) } ?: emptyList()
                ResultadoLugares(guardados, esOffline = true)
            }
        }

    private suspend fun leerZona(dao: LugarDao, zona: Zona): List<Lugar> =
        dao.enZona(zona.minLat, zona.maxLat, zona.minLng, zona.maxLng).map { it.aLugar() }

    private fun Lugar.aEntidad(ahora: Long) = LugarEntity(
        id = if (id != 0L) id else "$nombre|$latitud|$longitud".hashCode().toLong(),
        nombre = nombre,
        tipo = tipo,
        latitud = latitud,
        longitud = longitud,
        consultadoEn = ahora
    )

    private fun LugarEntity.aLugar() = Lugar(nombre, tipo, latitud, longitud, id)

    /** Recuadro (en grados) que contiene el círculo de búsqueda. */
    data class Zona(val minLat: Double, val maxLat: Double, val minLng: Double, val maxLng: Double) {
        companion object {
            fun alrededorDe(centro: Coordenada, radioMetros: Int): Zona {
                val dLat = radioMetros / METROS_POR_GRADO
                val dLng = radioMetros / (METROS_POR_GRADO * cos(Math.toRadians(centro.latitud)))
                return Zona(
                    centro.latitud - dLat, centro.latitud + dLat,
                    centro.longitud - dLng, centro.longitud + dLng
                )
            }
        }
    }

    companion object {
        private const val METROS_POR_GRADO = 111_320.0

        /** Los lugares guardados caducan a los 7 días. */
        const val VIGENCIA_MS = 7L * 24 * 60 * 60 * 1000
    }
}
