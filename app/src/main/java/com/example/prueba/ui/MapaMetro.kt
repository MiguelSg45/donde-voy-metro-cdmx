package com.example.prueba.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.drawable.GradientDrawable
import androidx.core.content.ContextCompat
import androidx.preference.PreferenceManager
import com.example.prueba.BuildConfig
import com.example.prueba.model.Coordenada
import com.example.prueba.model.Estacion
import com.example.prueba.model.LineaMetro
import com.example.prueba.model.Lugar
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import org.osmdroid.tileprovider.tilesource.XYTileSource
import java.io.File

/**
 * Parte visual compartida por las tres versiones (MVC, MVP y MVVM):
 * dibuja líneas, estaciones, ruta y lugares sobre el mapa de OSMDroid.
 * No contiene lógica del Metro.
 */
class MapaMetro(private val context: Context, private val map: MapView) {

    private var ubicacion: MyLocationNewOverlay? = null
    private var rutaOverlay: Polyline? = null
    private val marcadoresLugares = mutableListOf<Marker>()

    init {
        map.setTileSource(crearFuenteCarto())
        map.setMultiTouchControls(true)
        map.controller.setZoom(12.0)
        map.controller.setCenter(GeoPoint(19.4284, -99.1277))
    }

    private fun crearFuenteCarto() = object : XYTileSource(
        "CartoVoyager", 0, 20, 256, ".png",
        arrayOf("https://basemaps.cartocdn.com/rastertiles/voyager/"),
        "© OpenStreetMap contributors, © CARTO"
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String =
            super.getTileURLString(pMapTileIndex) +
                if (BuildConfig.CARTO_KEY.isNotBlank()) "?key=" + BuildConfig.CARTO_KEY else ""
    }

    fun dibujarLineas(lineas: List<LineaMetro>, afluencia: String) {
        val marcadores = mutableListOf<Marker>()
        for (linea in lineas) {
            val color = Color.parseColor(linea.color)
            val puntos = linea.estaciones.map { GeoPoint(it.latitud, it.longitud) }
            map.overlays.add(Polyline().apply {
                setPoints(puntos)
                outlinePaint.color = color
                outlinePaint.strokeWidth = 10f
            })
            for (estacion in linea.estaciones) {
                marcadores.add(crearMarcador(estacion, color, afluencia))
            }
        }
        // Los marcadores se agregan al final para quedar encima de las líneas
        map.overlays.addAll(marcadores)
        map.invalidate()
    }

    private fun crearMarcador(estacion: Estacion, color: Int, afluencia: String): Marker {
        val circulo = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
            setStroke(4, Color.WHITE)
            setSize(36, 36)
        }
        return Marker(map).apply {
            position = GeoPoint(estacion.latitud, estacion.longitud)
            title = estacion.nombre
            snippet = "${estacion.lineas}\nAfluencia: $afluencia"
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            icon = circulo
        }
    }

    fun dibujarRuta(estaciones: List<Estacion>) {
        rutaOverlay?.let { map.overlays.remove(it) }
        rutaOverlay = null
        if (estaciones.size >= 2) {
            val nueva = Polyline().apply {
                setPoints(estaciones.map { GeoPoint(it.latitud, it.longitud) })
                outlinePaint.color = Color.BLACK
                outlinePaint.strokeWidth = 12f
                outlinePaint.pathEffect = DashPathEffect(floatArrayOf(20f, 10f), 0f)
            }
            rutaOverlay = nueva
            map.overlays.add(nueva)
        }
        map.invalidate()
    }

    fun mostrarLugares(lugares: List<Lugar>) {
        marcadoresLugares.forEach { map.overlays.remove(it) }
        marcadoresLugares.clear()
        for (lugar in lugares) {
            val marcador = Marker(map).apply {
                position = GeoPoint(lugar.latitud, lugar.longitud)
                title = "${lugar.emoji} ${lugar.nombre}"
                snippet = lugar.tipo
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            marcadoresLugares.add(marcador)
            map.overlays.add(marcador)
        }
        map.invalidate()
    }

    // ---------- Ubicación (GPS) ----------

    fun tienePermisoUbicacion(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    fun activarUbicacion() {
        if (ubicacion != null) return
        val overlay = MyLocationNewOverlay(GpsMyLocationProvider(context), map)
        overlay.enableMyLocation()
        map.overlays.add(overlay)
        ubicacion = overlay
    }

    fun ubicacionActual(): Coordenada? =
        ubicacion?.myLocation?.let { Coordenada(it.latitude, it.longitude) }

    fun centrarEn(coordenada: Coordenada) {
        map.controller.animateTo(GeoPoint(coordenada.latitud, coordenada.longitud))
    }

    // ---------- Ciclo de vida ----------

    fun alReanudar() {
        map.onResume()
        ubicacion?.enableMyLocation()
    }

    fun alPausar() {
        map.onPause()
        ubicacion?.disableMyLocation()
    }

    companion object {
        /** Debe llamarse ANTES de setContentView. */
        fun configurarOsmdroid(context: Context) {
            val app = context.applicationContext
            val config = Configuration.getInstance()
            config.load(app, PreferenceManager.getDefaultSharedPreferences(app))
            config.userAgentValue = "AdondeVoyMetroCDMX/1.0 (proyecto escolar; ${app.packageName})"
            // Caché de teselas en almacenamiento interno: no requiere permiso de almacenamiento
            val base = File(app.filesDir, "osmdroid").apply { mkdirs() }
            config.osmdroidBasePath = base
            config.osmdroidTileCache = File(base, "tiles").apply { mkdirs() }
            config.tileFileSystemCacheMaxBytes = 100L * 1024 * 1024
            config.tileFileSystemCacheTrimBytes = 80L * 1024 * 1024
        }
    }
}
