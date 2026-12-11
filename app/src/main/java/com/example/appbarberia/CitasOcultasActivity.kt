package com.example.appbarberia

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CitasOcultasActivity : ActivityBase() {

    private lateinit var dbHelper: BarberiaDatabaseHelper
    private lateinit var adaptador: AdaptadorCitas
    private lateinit var rvCitasOcultas: RecyclerView
    private lateinit var tvSinCitasOcultas: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_citas_ocultas)

        configurarMenuInferior(R.id.nav_ocultas)

        dbHelper = BarberiaDatabaseHelper(this)
        rvCitasOcultas = findViewById(R.id.rvCitasOcultas)
        tvSinCitasOcultas = findViewById(R.id.tvSinCitasOcultas)

        rvCitasOcultas.layoutManager = LinearLayoutManager(this)

        adaptador = AdaptadorCitas(
            citas = emptyList(),
            esVistaOcultas = true,
            onEditarClick = {},
            onOcultarRestaurarClick = { cita ->
                dbHelper.cambiarEstadoOculta(cita.id, 0)
                Toast.makeText(this, getString(R.string.toast_cita_restaurada), Toast.LENGTH_SHORT).show()
                cargarCitasOcultas()
            },
            onEliminarClick = { cita ->
                confirmarEliminacion(cita)
            },
            onTarjetaClick = { cita ->
                AlertDialog.Builder(this)
                    .setTitle("Cita oculta: ${cita.cliente}")
                    .setMessage(
                        "Servicio: ${cita.servicio}\n" +
                                "Barbero: ${cita.barbero}\n" +
                                "Fecha: ${cita.fecha}\n" +
                                "Hora: ${cita.hora}"
                    )
                    .setPositiveButton("Aceptar", null)
                    .show()
            }
        )

        rvCitasOcultas.adapter = adaptador
        cargarCitasOcultas()
    }

    override fun onResume() {
        super.onResume()
        configurarMenuInferior(R.id.nav_ocultas)
        cargarCitasOcultas()
    }

    private fun cargarCitasOcultas() {
        val citas = dbHelper.obtenerCitas(oculta = 1)
        adaptador.actualizarLista(citas)
        tvSinCitasOcultas.visibility = if (citas.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun confirmarEliminacion(cita: Cita) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialogo_eliminar_titulo))
            .setMessage("${getString(R.string.dialogo_eliminar_mensaje)}\n\nCliente: ${cita.cliente}")
            .setPositiveButton(getString(R.string.dialogo_confirmar)) { _, _ ->
                dbHelper.eliminarCita(cita.id)
                Toast.makeText(this, getString(R.string.toast_cita_eliminada), Toast.LENGTH_SHORT).show()
                cargarCitasOcultas()
            }
            .setNegativeButton(getString(R.string.dialogo_cancelar), null)
            .show()
    }
}