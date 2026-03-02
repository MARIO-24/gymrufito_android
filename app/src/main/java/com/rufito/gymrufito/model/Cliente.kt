package com.rufito.gymrufito.model

import com.google.gson.annotations.SerializedName
import java.util.*

data class Cliente(
    @SerializedName("id_cliente") val id_cliente: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("apellidos") val apellidos: String,
    @SerializedName("fecha_nacimiento") val fecha_nacimiento: String,
    @SerializedName("plan_contratado") val plan_contratado: String,
    @SerializedName("activo") val activo: Int,
    @SerializedName("telefono") val telefono: String?,
    @SerializedName("correo") val correo: String?,
    @SerializedName("direccion") val direccion: String?
)