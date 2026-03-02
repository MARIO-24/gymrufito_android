package com.rufito.gymrufito.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.rufito.gymrufito.R
import com.rufito.gymrufito.model.Cliente
import com.rufito.gymrufito.viewmodel.MainViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var btnAgregarCliente: FloatingActionButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ClienteAdapter

    private val viewModel: MainViewModel by viewModels()

    private var paginaActual = 1
    private val TAMANO_PAGINA = 20
    private var cargandoPagina = false
    private var listaCompletaClientes: List<Cliente> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar vistas
        swipeRefresh = findViewById(R.id.swipeRefresh)
        btnAgregarCliente = findViewById(R.id.btnAgregarCliente)
        recyclerView = findViewById(R.id.recyclerViewClientes)

        // Configurar RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ClienteAdapter(
            context = this,
            clientes = mutableListOf(),
            onDelete = { cliente -> eliminarCliente(cliente) }
        )
        recyclerView.adapter = adapter

        // Observa cambios en clientes
        viewModel.clientes.observe(this) { clientes ->
            listaCompletaClientes = clientes
            paginaActual = 1
            adapter.actualizarLista(clientes.take(TAMANO_PAGINA))
            cargandoPagina = false
            swipeRefresh.isRefreshing = false
        }

        viewModel.cargarClientes()

        // Swipe to refresh
        swipeRefresh.setOnRefreshListener {
            viewModel.cargarClientes()
        }

        // Botón agregar cliente
        btnAgregarCliente.setOnClickListener {
            val intent = Intent(this, AgregarClienteActivity::class.java)
            startActivity(intent)
        }

        // Paginación
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(rv, dx, dy)
                val layoutManager = rv.layoutManager as LinearLayoutManager
                val totalItems = layoutManager.itemCount
                val ultimoVisible = layoutManager.findLastVisibleItemPosition()

                if (!cargandoPagina && ultimoVisible >= totalItems - 5) {
                    cargarSiguientePagina()
                }
            }
        })
    }

    private fun cargarSiguientePagina() {
        val offset = paginaActual * TAMANO_PAGINA
        val nuevosClientes = listaCompletaClientes.drop(offset).take(TAMANO_PAGINA)

        if (nuevosClientes.isNotEmpty()) {
            cargandoPagina = true
            adapter.agregarALaLista(nuevosClientes)
            paginaActual++
            cargandoPagina = false
        }
    }

    private fun eliminarCliente(cliente: Cliente) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Cliente")
            .setMessage("¿Estás seguro de eliminar a ${cliente.nombre} ${cliente.apellidos}?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.eliminarCliente(cliente.id_cliente)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    fun buscarClientes(query: String) {
        val filtrados = listaCompletaClientes.filter {
            it.nombre.contains(query, true) ||
                    it.apellidos.contains(query, true) ||
                    (it.correo?.contains(query, true) ?: false) ||
                    (it.telefono?.contains(query, true) ?: false) ||
                    (it.direccion?.contains(query, true) ?: false)
        }
        adapter.actualizarLista(filtrados)
    }

    private fun editarCliente(cliente: Cliente) {
        val intent = Intent(this, EditarClienteActivity::class.java)
        intent.putExtra("clienteEditarId", cliente.id_cliente)
        startActivity(intent)
    }
}