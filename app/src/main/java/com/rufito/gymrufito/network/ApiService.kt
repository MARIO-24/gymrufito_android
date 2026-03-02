package com.rufito.gymrufito.network

import com.rufito.gymrufito.model.Cliente
import com.rufito.gymrufito.model.ClienteRequest
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    @GET("api/clientes")
    fun getClientes(): Call<List<Cliente>>

    @POST("api/clientes")
    fun crearCliente(@Body cliente: ClienteRequest): Call<Cliente>

    @PUT("api/clientes/{id_cliente}")
    fun editarCliente(
        @Path("id_cliente") id: Int,
        @Body cliente: ClienteRequest
    ): Call<Cliente>

    @DELETE("api/clientes/{id_cliente}")
    fun eliminarCliente(
        @Path("id_cliente") id: Int
    ): Call<Unit>
}