package com.example.appbarberia

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class BarberiaDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, NOMBRE_BD, null, VERSION_BD) {

    companion object {
        private const val NOMBRE_BD = "barberia_citas.db"
        private const val VERSION_BD = 1

        const val TABLA_CITAS = "citas"
        const val COL_ID = "id"
        const val COL_CLIENTE = "cliente"
        const val COL_TELEFONO = "telefono"
        const val COL_BARBERO = "barbero"
        const val COL_SERVICIO = "servicio"
        const val COL_FECHA = "fecha"
        const val COL_HORA = "hora"
        const val COL_OCULTA = "oculta"
        const val COL_FOTO_URI = "foto_uri"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val crearTabla = """
            CREATE TABLE $TABLA_CITAS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CLIENTE TEXT NOT NULL,
                $COL_TELEFONO TEXT,
                $COL_BARBERO TEXT NOT NULL,
                $COL_SERVICIO TEXT NOT NULL,
                $COL_FECHA TEXT NOT NULL,
                $COL_HORA TEXT NOT NULL,
                $COL_OCULTA INTEGER NOT NULL DEFAULT 0,
                $COL_FOTO_URI TEXT
            )
        """.trimIndent()
        db.execSQL(crearTabla)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLA_CITAS")
        onCreate(db)
    }

    // ALTAS
    fun insertarCita(cita: Cita): Long {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put(COL_CLIENTE, cita.cliente.trim())
            put(COL_TELEFONO, cita.telefono.trim())
            put(COL_BARBERO, cita.barbero.trim())
            put(COL_SERVICIO, cita.servicio.trim())
            put(COL_FECHA, cita.fecha.trim())
            put(COL_HORA, cita.hora.trim())
            put(COL_OCULTA, cita.oculta)
            put(COL_FOTO_URI, cita.fotoUri)
        }
        val resultado = db.insert(TABLA_CITAS, null, valores)
        db.close()
        return resultado
    }

    // CONSULTA, 0 son las visibles/activas y 1 las ocultas
    fun obtenerCitas(oculta: Int = 0, filtroTexto: String = ""): List<Cita> {
        val lista = mutableListOf<Cita>()
        val db = readableDatabase

        val seleccionBase = "$COL_OCULTA = ?"
        val argumentosLista = mutableListOf(oculta.toString())

        val consultaFinal: String
        if (filtroTexto.isNotBlank()) {
            consultaFinal = """
                $seleccionBase AND (
                    $COL_CLIENTE LIKE ? OR
                    $COL_SERVICIO LIKE ? OR
                    $COL_BARBERO LIKE ?
                )
            """.trimIndent()
            val patron = "%${filtroTexto.trim()}%"
            argumentosLista.add(patron)
            argumentosLista.add(patron)
            argumentosLista.add(patron)
        } else {
            consultaFinal = seleccionBase
        }

        val cursor = db.query(
            TABLA_CITAS,
            null,
            consultaFinal,
            argumentosLista.toTypedArray(),
            null,
            null,
            "$COL_FECHA ASC, $COL_HORA ASC, $COL_ID DESC"
        )

        cursor.use {
            if (it.moveToFirst()) {
                do {
                    val cita = Cita(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        cliente = it.getString(it.getColumnIndexOrThrow(COL_CLIENTE)),
                        telefono = it.getString(it.getColumnIndexOrThrow(COL_TELEFONO)) ?: "",
                        barbero = it.getString(it.getColumnIndexOrThrow(COL_BARBERO)),
                        servicio = it.getString(it.getColumnIndexOrThrow(COL_SERVICIO)),
                        fecha = it.getString(it.getColumnIndexOrThrow(COL_FECHA)),
                        hora = it.getString(it.getColumnIndexOrThrow(COL_HORA)),
                        oculta = it.getInt(it.getColumnIndexOrThrow(COL_OCULTA)),
                        fotoUri = it.getString(it.getColumnIndexOrThrow(COL_FOTO_URI))
                    )
                    lista.add(cita)
                } while (it.moveToNext())
            }
        }

        db.close()
        return lista
    }

    // Consulta por id
    fun obtenerCitaPorId(id: Int): Cita? {
        val db = readableDatabase
        val cursor = db.query(
            TABLA_CITAS,
            null,
            "$COL_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )

        var cita: Cita? = null
        cursor.use {
            if (it.moveToFirst()) {
                cita = Cita(
                    id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                    cliente = it.getString(it.getColumnIndexOrThrow(COL_CLIENTE)),
                    telefono = it.getString(it.getColumnIndexOrThrow(COL_TELEFONO)) ?: "",
                    barbero = it.getString(it.getColumnIndexOrThrow(COL_BARBERO)),
                    servicio = it.getString(it.getColumnIndexOrThrow(COL_SERVICIO)),
                    fecha = it.getString(it.getColumnIndexOrThrow(COL_FECHA)),
                    hora = it.getString(it.getColumnIndexOrThrow(COL_HORA)),
                    oculta = it.getInt(it.getColumnIndexOrThrow(COL_OCULTA)),
                    fotoUri = it.getString(it.getColumnIndexOrThrow(COL_FOTO_URI))
                )
            }
        }
        db.close()
        return cita
    }

    // Modificar
    fun actualizarCita(cita: Cita): Int {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put(COL_CLIENTE, cita.cliente.trim())
            put(COL_TELEFONO, cita.telefono.trim())
            put(COL_BARBERO, cita.barbero.trim())
            put(COL_SERVICIO, cita.servicio.trim())
            put(COL_FECHA, cita.fecha.trim())
            put(COL_HORA, cita.hora.trim())
            put(COL_OCULTA, cita.oculta)
            put(COL_FOTO_URI, cita.fotoUri)
        }
        val filas = db.update(
            TABLA_CITAS,
            valores,
            "$COL_ID = ?",
            arrayOf(cita.id.toString())
        )
        db.close()
        return filas
    }

    // Ocultar las citas 1 o restaurar las citas 0
    fun cambiarEstadoOculta(id: Int, oculta: Int): Int {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put(COL_OCULTA, oculta)
        }
        val filas = db.update(
            TABLA_CITAS,
            valores,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
        db.close()
        return filas
    }

    // BAJAS
    fun eliminarCita(id: Int): Int {
        val db = writableDatabase
        val filas = db.delete(
            TABLA_CITAS,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
        db.close()
        return filas
    }
}