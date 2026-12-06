package com.example.prueba

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationSet
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val contenedor = findViewById<LinearLayout>(R.id.contenedor)

        // Las dos animaciones se combinan: una segunda llamada a startAnimation cancelaría la primera
        val animacion = AnimationSet(false).apply {
            addAnimation(AnimationUtils.loadAnimation(this@SplashActivity, R.anim.fade_in))
            addAnimation(AnimationUtils.loadAnimation(this@SplashActivity, R.anim.slide_up))
        }
        contenedor.startAnimation(animacion)

        contenedor.postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 2500)
    }
}
