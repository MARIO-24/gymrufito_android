package com.rufito.gymrufito.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.gson.Gson
import com.rufito.gymrufito.model.Cliente
import com.rufito.gymrufito.model.ClienteRequest
import com.rufito.gymrufito.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel : ViewModel() {

    private val _clientes = MutableLiveData<List<Cliente>>()
    val clientes: LiveData<List<Cliente>> = _clientes

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val gson = Gson()

    fun cargarClientes() {
        _isLoading.value = true
        RetrofitClient.api.getClientes().enqueue(object : Callback<List<Cliente>> {
            override fun onResponse(call: Call<List<Cliente>>, response: Response<List<Cliente>>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _clientes.value = response.body() ?: emptyList()
                } else {
                    Log.e("MainViewModel", "Error cargando clientes: ${response.code()} - ${response.errorBody()?.string()}")
                }
            }

            override fun onFailure(call: Call<List<Cliente>>, t: Throwable) {
                _isLoading.value = false
                Log.e("MainViewModel", "Fallo en cargarClientes", t)
            }
        })
    }

    fun crearCliente(request: ClienteRequest) {
        val fechaFormateada = try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            sdf.format(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(request.fecha_nacimiento) ?: Date())
        } catch (e: Exception) {
            request.fecha_nacimiento
        }

        val clienteFinal = request.copy(fecha_nacimiento = fechaFormateada)

        Log.d("MainViewModel", "Creando cliente: ${gson.toJson(clienteFinal)}")

        RetrofitClient.api.crearCliente(clienteFinal).enqueue(object : Callback<Cliente> {
            override fun onResponse(call: Call<Cliente>, response: Response<Cliente>) {
                if (response.isSuccessful) {
                    Log.d("MainViewModel", "Cliente creado correctamente")
                    cargarClientes()
                } else {
                    Log.e("MainViewModel", "Error creando cliente: ${response.code()} - ${response.errorBody()?.string()}")
                }
            }

            override fun onFailure(call: Call<Cliente>, t: Throwable) {
                Log.e("MainViewModel", "Fallo en crearCliente", t)
            }
        })
    }

    fun editarCliente(clienteOriginal: Cliente, requestActual: ClienteRequest) {
        if (!hayCambios(clienteOriginal, requestActual)) return

        val fechaFormateada = try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            sdf.format(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(requestActual.fecha_nacimiento) ?: Date())
        } catch (e: Exception) {
            requestActual.fecha_nacimiento
        }

        val clienteFinal = requestActual.copy(fecha_nacimiento = fechaFormateada)

        Log.d("MainViewModel", "Editando cliente ID ${clienteOriginal.id_cliente}: ${gson.toJson(clienteFinal)}")

        RetrofitClient.api.editarCliente(clienteOriginal.id_cliente, clienteFinal).enqueue(object : Callback<Cliente> {
            override fun onResponse(call: Call<Cliente>, response: Response<Cliente>) {
                if (response.isSuccessful) {
                    Log.d("MainViewModel", "Cliente editado correctamente")
                    cargarClientes()
                } else {
                    Log.e("MainViewModel", "Error editando cliente: ${response.code()} - ${response.errorBody()?.string()}")
                }
            }

            override fun onFailure(call: Call<Cliente>, t: Throwable) {
                Log.e("MainViewModel", "Fallo en editarCliente", t)
            }
        })
    }

    fun eliminarCliente(id_cliente: Int) {
        Log.d("MainViewModel", "Eliminando cliente ID $id_cliente")
        RetrofitClient.api.eliminarCliente(id_cliente).enqueue(object : Callback<Unit> {
            override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                if (response.isSuccessful) {
                    Log.d("MainViewModel", "Cliente eliminado correctamente")
                    cargarClientes()
                } else {
                    Log.e("MainViewModel", "Error eliminando cliente: ${response.code()} - ${response.errorBody()?.string()}")
                }
            }

            override fun onFailure(call: Call<Unit>, t: Throwable) {
                Log.e("MainViewModel", "Fallo en eliminarCliente", t)
            }
        })
    }

    private fun hayCambios(original: Cliente, actual: ClienteRequest): Boolean {
        return original.nombre != actual.nombre ||
                original.apellidos != actual.apellidos ||
                original.correo != actual.correo ||
                original.telefono != actual.telefono ||
                original.direccion != actual.direccion ||
                original.plan_contratado != actual.plan_contratado ||
                original.fecha_nacimiento != actual.fecha_nacimiento ||
                original.activo != actual.activo // <- detectar cambios en el switch
    }
}