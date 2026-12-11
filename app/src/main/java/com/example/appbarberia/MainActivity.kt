package com.example.appbarberia

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : ActivityBase() {

    private lateinit var dbHelper: BarberiaDatabaseHelper
    private lateinit var adaptador: AdaptadorCitas
    private lateinit var rvCitasActivas: RecyclerView
    private lateinit var tvSinCitasMain: TextView
    private lateinit var etBuscarCita: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        configurarMenuInferior(R.id.nav_citas)

        dbHelper = BarberiaDatabaseHelper(this)
        rvCitasActivas = findViewById(R.id.rvCitasActivas)
        tvSinCitasMain = findViewById(R.id.tvSinCitasMain)
        etBuscarCita = findViewById(R.id.etBuscarCita)

        rvCitasActivas.layoutManager = LinearLayoutManager(this)

        adaptador = AdaptadorCitas(
            citas = emptyList(),
            esVistaOcultas = false,
            onEditarClick = { cita ->
                val intent = Intent(this, AgregarCitaActivity::class.java)
                intent.putExtra("EXTRA_CITA_ID", cita.id)
                startActivity(intent)
            },
            onOcultarRestaurarClick = { cita ->
                dbHelper.cambiarEstadoOculta(cita.id, 1)
                Toast.makeText(this, getString(R.string.toast_cita_ocultada), Toast.LENGTH_SHORT).show()
                cargarCitas(etBuscarCita.text?.toString().orEmpty())
            },
            onEliminarClick = { cita ->
                confirmarEliminacion(cita)
            },
            onTarjetaClick = { cita ->
                mostrarDetalleCita(cita)
            }
        )

        rvCitasActivas.adapter = adaptador

        etBuscarCita.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                cargarCitas(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        cargarCitas()
    }

    override fun onResume() {
        super.onResume()
        configurarMenuInferior(R.id.nav_citas)
        cargarCitas(etBuscarCita.text?.toString().orEmpty())
    }

    private fun cargarCitas(filtro: String = "") {
        val citas = dbHelper.obtenerCitas(oculta = 0, filtroTexto = filtro)
        adaptador.actualizarLista(citas)
        tvSinCitasMain.visibility = if (citas.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun confirmarEliminacion(cita: Cita) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialogo_eliminar_titulo))
            .setMessage("${getString(R.string.dialogo_eliminar_mensaje)}\n\nCliente: ${cita.cliente} (${cita.fecha} ${cita.hora})")
            .setPositiveButton(getString(R.string.dialogo_confirmar)) { _, _ ->
                dbHelper.eliminarCita(cita.id)
                Toast.makeText(this, getString(R.string.toast_cita_eliminada), Toast.LENGTH_SHORT).show()
                cargarCitas(etBuscarCita.text?.toString().orEmpty())
            }
            .setNegativeButton(getString(R.string.dialogo_cancelar), null)
            .show()
    }

    private fun mostrarDetalleCita(cita: Cita) {
        val infoTel = if (cita.telefono.isNotBlank()) cita.telefono else "No registrado"
        AlertDialog.Builder(this)
            .setTitle("Cita de ${cita.cliente}")
            .setMessage(
                "Servicio: ${cita.servicio}\n" +
                        "Barbero: ${cita.barbero}\n" +
                        "Fecha: ${cita.fecha}\n" +
                        "Hora: ${cita.hora}\n" +
                        "Teléfono: $infoTel"
            )
            .setPositiveButton("Aceptar", null)
            .show()
    }
}