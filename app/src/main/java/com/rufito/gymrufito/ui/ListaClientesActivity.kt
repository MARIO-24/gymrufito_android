package com.rufito.gymrufito.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.rufito.gymrufito.R
import com.rufito.gymrufito.model.Cliente

class ListaClientesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var clienteAdapter: ClienteAdapter
    private val listaClientes = mutableListOf<Cliente>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_clientes)

        recyclerView = findViewById(R.id.recyclerViewClientes)
        clienteAdapter = ClienteAdapter(this, listaClientes) { cliente ->
            eliminarCliente(cliente)
        }

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@ListaClientesActivity)
            adapter = clienteAdapter
        }

        cargarClientes()
    }

    private fun cargarClientes() {
        listaClientes.add(
            Cliente(
                1, "Mario", "Sánchez", "15/03/2004",
                "Mensual", 1, "691922850", "mariosanxezr24@gmail.com", "Calle Falsa 123"
            )
        )
        clienteAdapter.notifyDataSetChanged()
    }

    private fun eliminarCliente(cliente: Cliente) {
        listaClientes.remove(cliente)
        clienteAdapter.notifyDataSetChanged()
    }
}