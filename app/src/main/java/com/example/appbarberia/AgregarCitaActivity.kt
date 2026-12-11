package com.example.appbarberia

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts

class AgregarCitaActivity : ActivityBase() {

    private lateinit var dbHelper: BarberiaDatabaseHelper
    private lateinit var tvTituloFormulario: TextView
    private lateinit var etCliente: EditText
    private lateinit var etTelefono: EditText
    private lateinit var etBarbero: EditText
    private lateinit var etServicio: EditText
    private lateinit var etFecha: EditText
    private lateinit var etHora: EditText
    private lateinit var ivPreviewFoto: ImageView
    private lateinit var btnSeleccionarFoto: Button
    private lateinit var btnGuardarCita: Button

    private var citaIdEditar: Int = -1
    private var citaOcultaActual: Int = 0
    private var fotoUriSeleccionada: String? = null

    private val selectorImagen = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Algunos proveedores de galería no otorgan permiso persistente; igual sirve durante la sesión
            }
            fotoUriSeleccionada = uri.toString()
            ivPreviewFoto.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_cita)

        configurarMenuInferior(R.id.nav_agendar)

        dbHelper = BarberiaDatabaseHelper(this)
        tvTituloFormulario = findViewById(R.id.tvTituloFormulario)
        etCliente = findViewById(R.id.etCliente)
        etTelefono = findViewById(R.id.etTelefono)
        etBarbero = findViewById(R.id.etBarbero)
        etServicio = findViewById(R.id.etServicio)
        etFecha = findViewById(R.id.etFecha)
        etHora = findViewById(R.id.etHora)
        ivPreviewFoto = findViewById(R.id.ivPreviewFoto)
        btnSeleccionarFoto = findViewById(R.id.btnSeleccionarFoto)
        btnGuardarCita = findViewById(R.id.btnGuardarCita)

        citaIdEditar = intent.getIntExtra("EXTRA_CITA_ID", -1)
        if (citaIdEditar != -1) {
            cargarCitaExistente(citaIdEditar)
        }

        btnSeleccionarFoto.setOnClickListener {
            selectorImagen.launch("image/*")
        }

        btnGuardarCita.setOnClickListener {
            guardarCita()
        }
    }

    override fun onResume() {
        super.onResume()
        configurarMenuInferior(R.id.nav_agendar)
    }

    private fun cargarCitaExistente(id: Int) {
        val cita = dbHelper.obtenerCitaPorId(id) ?: return
        citaOcultaActual = cita.oculta
        fotoUriSeleccionada = cita.fotoUri

        tvTituloFormulario.text = getString(R.string.titulo_editar)
        btnGuardarCita.text = getString(R.string.btn_actualizar)

        etCliente.setText(cita.cliente)
        etTelefono.setText(cita.telefono)
        etBarbero.setText(cita.barbero)
        etServicio.setText(cita.servicio)
        etFecha.setText(cita.fecha)
        etHora.setText(cita.hora)

        if (!cita.fotoUri.isNullOrBlank()) {
            try {
                ivPreviewFoto.setImageURI(Uri.parse(cita.fotoUri))
            } catch (_: Exception) {
                ivPreviewFoto.setImageResource(android.R.drawable.ic_menu_camera)
            }
        }
    }

    private fun guardarCita() {
        val cliente = etCliente.text?.toString()?.trim().orEmpty()
        val telefono = etTelefono.text?.toString()?.trim().orEmpty()
        val barbero = etBarbero.text?.toString()?.trim().orEmpty()
        val servicio = etServicio.text?.toString()?.trim().orEmpty()
        val fecha = etFecha.text?.toString()?.trim().orEmpty()
        val hora = etHora.text?.toString()?.trim().orEmpty()

        if (cliente.isEmpty() || barbero.isEmpty() || servicio.isEmpty() || fecha.isEmpty() || hora.isEmpty()) {
            Toast.makeText(this, getString(R.string.toast_campos_requeridos), Toast.LENGTH_SHORT).show()
            return
        }

        if (citaIdEditar == -1) {
            val nuevaCita = Cita(
                cliente = cliente,
                telefono = telefono,
                barbero = barbero,
                servicio = servicio,
                fecha = fecha,
                hora = hora,
                oculta = 0,
                fotoUri = fotoUriSeleccionada
            )
            dbHelper.insertarCita(nuevaCita)
            Toast.makeText(this, getString(R.string.toast_cita_guardada), Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        } else {
            val citaActualizada = Cita(
                id = citaIdEditar,
                cliente = cliente,
                telefono = telefono,
                barbero = barbero,
                servicio = servicio,
                fecha = fecha,
                hora = hora,
                oculta = citaOcultaActual,
                fotoUri = fotoUriSeleccionada
            )
            dbHelper.actualizarCita(citaActualizada)
            Toast.makeText(this, getString(R.string.toast_cita_actualizada), Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}