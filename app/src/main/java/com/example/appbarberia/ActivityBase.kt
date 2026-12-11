package com.example.appbarberia

import android.content.Intent
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

open class ActivityBase : AppCompatActivity() {

    protected fun configurarMenuInferior(itemSeleccionadoId: Int) {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation) ?: return

        bottomNav.selectedItemId = itemSeleccionadoId

        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == itemSeleccionadoId) {
                return@setOnItemSelectedListener true
            }

            val intent = when (item.itemId) {
                R.id.nav_citas -> Intent(this, MainActivity::class.java)
                R.id.nav_agendar -> Intent(this, AgregarCitaActivity::class.java)
                R.id.nav_ocultas -> Intent(this, CitasOcultasActivity::class.java)
                R.id.nav_nosotros -> Intent(this, NosotrosActivity::class.java)
                else -> null
            }

            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(intent)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
                } else {
                    @Suppress("DEPRECATION")
                    overridePendingTransition(0, 0)
                }
                finish()
                true
            } else {
                false
            }
        }
    }
}