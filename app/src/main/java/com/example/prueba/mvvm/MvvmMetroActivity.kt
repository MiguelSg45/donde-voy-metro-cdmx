package com.example.prueba.mvvm

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.prueba.R
import com.example.prueba.ui.AjusteInsets
import com.example.prueba.ui.DialogosMetro
import com.example.prueba.ui.MapaMetro
import com.example.prueba.ui.NotificacionesMetro
import com.example.prueba.ui.PermisosMetro
import com.example.prueba.ui.SelectorVersion

/** MVVM: la Activity observa los datos del ViewModel y le reenvía los clics. */
class MvvmMetroActivity : AppCompatActivity() {

    private lateinit var viewModel: MetroViewModel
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
        viewModel = ViewModelProvider(this, MetroViewModelFactory(this))[MetroViewModel::class.java]

        permisos = PermisosMetro(this) { mapa.activarUbicacion() }
        permisos.iniciar(mapa.tienePermisoUbicacion())

        mapa.dibujarLineas(viewModel.lineas, viewModel.afluencia)
        observarViewModel()
        conectarBotones()
    }

    private fun observarViewModel() {
        viewModel.ruta.observe(this) { mapa.dibujarRuta(it) }
        viewModel.lugares.observe(this) { mapa.mostrarLugares(it) }

        viewModel.mensaje.observe(this) { evento ->
            evento.obtenerSiNoConsumido()?.let {
                Toast.makeText(this, it.texto, if (it.largo) Toast.LENGTH_LONG else Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.notificacion.observe(this) { evento ->
            evento.obtenerSiNoConsumido()?.let {
                NotificacionesMetro.enviarNotificacion(this, it.titulo, it.mensaje)
            }
        }
        viewModel.centrarEn.observe(this) { evento ->
            evento.obtenerSiNoConsumido()?.let { mapa.centrarEn(it) }
        }
        viewModel.selectorRuta.observe(this) { evento ->
            evento.obtenerSiNoConsumido()?.let { estaciones ->
                DialogosMetro.seleccionarRuta(this, estaciones) { origen, destino ->
                    viewModel.onRutaCalculada(origen, destino)
                }
            }
        }
        viewModel.selectorReporte.observe(this) { evento ->
            evento.obtenerSiNoConsumido()?.let { selector ->
                DialogosMetro.seleccionarReporte(this, selector.estaciones, selector.niveles) { estacion, nivel ->
                    viewModel.onReporteEnviado(estacion, nivel)
                }
            }
        }
        viewModel.informacion.observe(this) { evento ->
            evento.obtenerSiNoConsumido()?.let {
                DialogosMetro.informacion(this, it.titulo, it.mensaje)
            }
        }
    }

    private fun conectarBotones() {
        findViewById<TextView>(R.id.tvVistaActual).apply {
            text = "Vista: MVVM"
            setOnClickListener { SelectorVersion.mostrar(this@MvvmMetroActivity) }
        }
        findViewById<Button>(R.id.btnVolver).setOnClickListener { finish() }

        findViewById<Button>(R.id.btnMyLocation).setOnClickListener {
            viewModel.onMiUbicacionClicked(mapa.ubicacionActual())
        }
        findViewById<Button>(R.id.btnCercana).setOnClickListener {
            viewModel.onCercanaClicked(mapa.ubicacionActual())
        }
        findViewById<Button>(R.id.btnRuta).setOnClickListener { viewModel.onRutaClicked() }
        findViewById<Button>(R.id.btnReportar).setOnClickListener { viewModel.onReporteClicked() }
        findViewById<Button>(R.id.btnInfo).setOnClickListener { viewModel.onInfoClicked() }
        findViewById<Button>(R.id.btnLugares).setOnClickListener {
            viewModel.onLugaresClicked(mapa.ubicacionActual())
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
