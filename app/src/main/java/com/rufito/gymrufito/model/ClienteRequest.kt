package com.rufito.gymrufito.model

data class ClienteRequest(
    val nombre: String,
    val apellidos: String,
    val fecha_nacimiento: String,
    val plan_contratado: String,
    val telefono: String?,
    val correo: String?,
    val direccion: String?,
    val activo: Int = 1 // <- asegurarse de que este campo se pase al backend
)