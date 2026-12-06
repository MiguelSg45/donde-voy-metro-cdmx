package com.example.prueba.mvc

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.prueba.R
import com.example.prueba.model.LugaresDataSource
import com.example.prueba.model.LugaresRepository
import com.example.prueba.model.MetroModel
import com.example.prueba.model.ReporteRepository
import com.example.prueba.model.ReportesDataSource
import com.example.prueba.ui.AjusteInsets
import com.example.prueba.ui.DialogosMetro
import com.example.prueba.ui.MapaMetro
import com.example.prueba.ui.NotificacionesMetro
import com.example.prueba.ui.PermisosMetro
import com.example.prueba.ui.SelectorVersion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * MVC: la Activity hace de Vista y Controlador a la vez.
 * Lee los eventos de los botones, consulta el Modelo y actualiza la pantalla.
 */
class MvcMetroActivity : AppCompatActivity() {

    private lateinit var model: MetroModel
    private lateinit var lugaresRepository: LugaresDataSource
    private lateinit var reporteRepository: ReportesDataSource
    private lateinit var mapa: MapaMetro
    private lateinit var permisos: PermisosMetro

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapaMetro.configurarOsmdroid(this)
        setContentView(R.layout.activity_metro)
        AjusteInsets.aplicar(
            this, findViewById(R.id.raiz), findViewById(R.id.barraSuperior), findViewById(R.id.panelInferior)
        )

        model = MetroModel()
        lugaresRepository = LugaresRepository(this)
        reporteRepository = ReporteRepository(this)
        mapa = MapaMetro(this, findViewById(R.id.map))

        permisos = PermisosMetro(this) { mapa.activarUbicacion() }
        permisos.iniciar(mapa.tienePermisoUbicacion())

        mapa.dibujarLineas(model.lineas, model.nivelAfluencia())
        sincronizarReportesPendientes()

        findViewById<TextView>(R.id.tvVistaActual).apply {
            text = "Vista: MVC"
            setOnClickListener { SelectorVersion.mostrar(this@MvcMetroActivity) }
        }
        findViewById<Button>(R.id.btnVolver).setOnClickListener { finish() }

        findViewById<Button>(R.id.btnMyLocation).setOnClickListener { onMiUbicacionClicked() }
        findViewById<Button>(R.id.btnCercana).setOnClickListener { onCercanaClicked() }
        findViewById<Button>(R.id.btnRuta).setOnClickListener { onRutaClicked() }
        findViewById<Button>(R.id.btnReportar).setOnClickListener { onReportarClicked() }
        findViewById<Button>(R.id.btnInfo).setOnClickListener { onInfoClicked() }
        findViewById<Button>(R.id.btnLugares).setOnClickListener { onLugaresClicked() }
    }

    private fun sincronizarReportesPendientes() {
        lifecycleScope.launch {
            try {
                reporteRepository.sincronizarPendientes()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Se reintentará la próxima vez que se abra el mapa
            }
        }
    }

    private fun onMiUbicacionClicked() {
        val ubicacion = mapa.ubicacionActual()
        if (ubicacion == null) {
            Toast.makeText(this, "Buscando ubicación...", Toast.LENGTH_SHORT).show()
        } else {
            mapa.centrarEn(ubicacion)
        }
    }

    private fun onCercanaClicked() {
        val ubicacion = mapa.ubicacionActual()
        val texto = if (ubicacion == null) {
            "Sin ubicación"
        } else {
            model.estacionMasCercana(ubicacion)
                ?.let { "${it.nombre} (${it.textoDistancia})" }
                ?: "No encontrada"
        }
        Toast.makeText(this, "Más cercana: $texto", Toast.LENGTH_LONG).show()
    }

    private fun onRutaClicked() {
        DialogosMetro.seleccionarRuta(this, model.nombresEstaciones) { origen, destino ->
            if (origen == destino) {
                Toast.makeText(this, "Origen y destino son la misma estación", Toast.LENGTH_SHORT).show()
                return@seleccionarRuta
            }
            val ruta = model.buscarRuta(origen, destino)
            if (ruta.isEmpty()) {
                Toast.makeText(this, "No se encontró ruta", Toast.LENGTH_SHORT).show()
            } else {
                mapa.dibujarRuta(model.rutaComoEstaciones(ruta))
                val msg = "Ruta: ${ruta.size - 1} estaciones (${ruta.first()} → ${ruta.last()})"
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                NotificacionesMetro.enviarNotificacion(this, "🗺️ Ruta calculada", msg)
            }
        }
    }

    private fun onReportarClicked() {
        DialogosMetro.seleccionarReporte(
            this, model.nombresEstaciones, MetroModel.NIVELES_AFLUENCIA
        ) { estacion, nivel ->
            lifecycleScope.launch {
                try {
                    val resultado = reporteRepository.enviar(estacion, nivel)
                    Toast.makeText(this@MvcMetroActivity, resultado.mensaje, Toast.LENGTH_LONG).show()
                    val (titulo, texto) = resultado.notificacion(estacion, nivel)
                    NotificacionesMetro.enviarNotificacion(this@MvcMetroActivity, titulo, texto)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Toast.makeText(this@MvcMetroActivity, "❌ Error al guardar el reporte", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun onInfoClicked() {
        DialogosMetro.informacion(this, "ℹ️ Metro CDMX", model.textoInfo())
    }

    private fun onLugaresClicked() {
        val ubicacion = mapa.ubicacionActual()
        if (ubicacion == null) {
            Toast.makeText(this, "Activa tu ubicación primero", Toast.LENGTH_SHORT).show()
            return
        }
        Toast.makeText(this, "Buscando lugares cercanos...", Toast.LENGTH_SHORT).show()
        lifecycleScope.launch {
            try {
                val resultado = lugaresRepository.buscarCercanos(ubicacion)
                mapa.mostrarLugares(resultado.lugares)
                Toast.makeText(this@MvcMetroActivity, resultado.mensaje, Toast.LENGTH_LONG).show()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(this@MvcMetroActivity, "❌ Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mapa.alReanudar()
    }

    override fun onPause() {
        super.onPause()
        mapa.alPausar()
    }
}
