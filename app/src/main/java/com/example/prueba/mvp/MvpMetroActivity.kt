package com.example.prueba.mvp

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.prueba.R
import com.example.prueba.model.Coordenada
import com.example.prueba.model.Estacion
import com.example.prueba.model.LineaMetro
import com.example.prueba.model.Lugar
import com.example.prueba.model.LugaresRepository
import com.example.prueba.model.ReporteRepository
import com.example.prueba.ui.AjusteInsets
import com.example.prueba.ui.DialogosMetro
import com.example.prueba.ui.MapaMetro
import com.example.prueba.ui.NotificacionesMetro
import com.example.prueba.ui.PermisosMetro
import com.example.prueba.ui.SelectorVersion

/** MVP: la Activity solo muestra lo que el Presenter le ordena y le avisa de los clics. */
class MvpMetroActivity : AppCompatActivity(), MetroView {

    private lateinit var presenter: MetroPresenter
    private lateinit var mapa: MapaMetro
    private lateinit var permisos: PermisosMetro

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapaMetro.configurarOsmdroid(this)
        setContentView(R.layout.activity_metro)
        AjusteInsets.aplicar(
            this, findViewById(R.id.raiz), findViewById(R.id.barraSuperior), findViewById(R.id.panelInferior)
        )

        mapa = MapaMetro(this, findViewById(R.id.map))
        presenter = MetroPresenter(
            view = this,
            scope = lifecycleScope,
            lugares = LugaresRepository(this),
            reportes = ReporteRepository(this)
        )

        permisos = PermisosMetro(this) { mapa.activarUbicacion() }
        permisos.iniciar(mapa.tienePermisoUbicacion())

        presenter.onMapaListo()

        findViewById<TextView>(R.id.tvVistaActual).apply {
            text = "Vista: MVP"
            setOnClickListener { SelectorVersion.mostrar(this@MvpMetroActivity) }
        }
        findViewById<Button>(R.id.btnVolver).setOnClickListener { finish() }

        findViewById<Button>(R.id.btnMyLocation).setOnClickListener {
            presenter.onMiUbicacionSelected(mapa.ubicacionActual())
        }
        findViewById<Button>(R.id.btnCercana).setOnClickListener {
            presenter.onCercanaSelected(mapa.ubicacionActual())
        }
        findViewById<Button>(R.id.btnRuta).setOnClickListener { presenter.onRutaSelected() }
        findViewById<Button>(R.id.btnReportar).setOnClickListener { presenter.onReporteSelected() }
        findViewById<Button>(R.id.btnInfo).setOnClickListener { presenter.onInfoSelected() }
        findViewById<Button>(R.id.btnLugares).setOnClickListener {
            presenter.onLugaresSelected(mapa.ubicacionActual())
        }
    }

    // ---------- Implementación de MetroView ----------

    override fun mostrarLineas(lineas: List<LineaMetro>, afluencia: String) {
        mapa.dibujarLineas(lineas, afluencia)
    }

    override fun dibujarRuta(estaciones: List<Estacion>) {
        mapa.dibujarRuta(estaciones)
    }

    override fun mostrarLugares(lugares: List<Lugar>) {
        mapa.mostrarLugares(lugares)
    }

    override fun centrarEn(ubicacion: Coordenada) {
        mapa.centrarEn(ubicacion)
    }

    override fun mostrarSelectorRuta(estaciones: List<String>) {
        DialogosMetro.seleccionarRuta(this, estaciones) { origen, destino ->
            presenter.onRutaCalculada(origen, destino)
        }
    }

    override fun mostrarSelectorReporte(estaciones: List<String>, niveles: List<String>) {
        DialogosMetro.seleccionarReporte(this, estaciones, niveles) { estacion, nivel ->
            presenter.onReporteEnviado(estacion, nivel)
        }
    }

    override fun mostrarInformacion(titulo: String, mensaje: String) {
        DialogosMetro.informacion(this, titulo, mensaje)
    }

    override fun mostrarMensaje(texto: String, largo: Boolean) {
        Toast.makeText(this, texto, if (largo) Toast.LENGTH_LONG else Toast.LENGTH_SHORT).show()
    }

    override fun notificar(titulo: String, mensaje: String) {
        NotificacionesMetro.enviarNotificacion(this, titulo, mensaje)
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
