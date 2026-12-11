package com.example.appbarberia

data class Cita(
    val id: Int = 0,
    val cliente: String,
    val telefono: String = "",
    val barbero: String,
    val servicio: String,
    val fecha: String,
    val hora: String,
    val oculta: Int = 0,
    val fotoUri: String? = null
)