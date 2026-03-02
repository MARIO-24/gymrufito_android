package com.rufito.gymrufito.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.rufito.gymrufito.R

class SplashActivity : AppCompatActivity() {

    private val SPLASH_DURATION = 2000L // 2 segundos visibles

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val logo = findViewById<ImageView>(R.id.imgLogo)

        // Fade in
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        logo.startAnimation(fadeIn)

        // Después de la duración, fade out y pasar a MainActivity
        Handler(Looper.getMainLooper()).postDelayed({
            val fadeOut = AnimationUtils.loadAnimation(this, R.anim.fade_out)
            logo.startAnimation(fadeOut)

            // Lanzar MainActivity al terminar fade out
            Handler(Looper.getMainLooper()).postDelayed({
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }, 1000) // coincide con la duración de fade_out

        }, SPLASH_DURATION)
    }
}