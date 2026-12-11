package com.example.appbarberia

import android.os.Bundle

class NosotrosActivity : ActivityBase() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nosotros)
        configurarMenuInferior(R.id.nav_nosotros)
    }

    override fun onResume() {
        super.onResume()
        configurarMenuInferior(R.id.nav_nosotros)
    }
}