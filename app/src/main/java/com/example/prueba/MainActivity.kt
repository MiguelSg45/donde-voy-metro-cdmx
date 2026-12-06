package com.example.prueba

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.prueba.model.PreferenciasRepository
import com.example.prueba.mvc.MvcMetroActivity
import com.example.prueba.mvp.MvpMetroActivity
import com.example.prueba.mvvm.MvvmMetroActivity
import com.example.prueba.ui.SelectorVersion

/** Menú para abrir la app del metro en su versión MVC, MVP o MVVM. */
class MainActivity : AppCompatActivity() {

    private lateinit var prefsRepo: PreferenciasRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefsRepo = PreferenciasRepository(this)

        findViewById<Button>(R.id.btnMvc).setOnClickListener { abrir("MVC", MvcMetroActivity::class.java) }
        findViewById<Button>(R.id.btnMvp).setOnClickListener { abrir("MVP", MvpMetroActivity::class.java) }
        findViewById<Button>(R.id.btnMvvm).setOnClickListener { abrir("MVVM", MvvmMetroActivity::class.java) }
    }

    override fun onResume() {
        super.onResume()
        // Preferencia de usuario: ofrecer volver directo a la última versión usada
        val boton = findViewById<Button>(R.id.btnContinuar)
        val ultima = prefsRepo.obtenerUltimaVista()
        val clase = ultima?.let { SelectorVersion.claseDe(it) }
        if (ultima != null && clase != null) {
            boton.text = getString(R.string.main_continuar, ultima)
            boton.setOnClickListener { abrir(ultima, clase) }
            boton.visibility = android.view.View.VISIBLE
        } else {
            boton.visibility = android.view.View.GONE
        }
    }

    private fun abrir(nombre: String, clase: Class<out Activity>) {
        prefsRepo.guardarUltimaVista(nombre)
        startActivity(Intent(this, clase))
    }
}
