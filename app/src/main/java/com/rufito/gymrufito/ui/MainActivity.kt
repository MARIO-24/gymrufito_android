package com.rufito.gymrufito.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.rufito.gymrufito.R
import com.rufito.gymrufito.model.Cliente
import com.rufito.gymrufito.viewmodel.MainViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var btnAgregarCliente: FloatingActionButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ClienteAdapter
    private lateinit var etBuscar: TextInputEditText
    private lateinit var spinnerEstado: android.widget.Spinner
    private lateinit var spinnerPlan: android.widget.Spinner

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
        etBuscar = findViewById(R.id.etBuscar)
        spinnerEstado = findViewById(R.id.spinnerEstado)
        spinnerPlan = findViewById(R.id.spinnerPlan)

        // 🔍 Buscador y filtros
        etBuscar.doAfterTextChanged { filtrarClientes() }

        val estados = listOf("Todos", "Activo", "Inactivo")
        spinnerEstado.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, estados).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spinnerEstado.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                filtrarClientes()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        val planes = listOf("Todos", "Mensual", "Trimestral", "Anual")
        spinnerPlan.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, planes).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spinnerPlan.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                filtrarClientes()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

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
        swipeRefresh.setOnRefreshListener { viewModel.cargarClientes() }

        // Botón agregar cliente
        btnAgregarCliente.setOnClickListener {
            startActivity(Intent(this, AgregarClienteActivity::class.java))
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
            .setPositiveButton("Eliminar") { _, _ -> viewModel.eliminarCliente(cliente.id_cliente) }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun filtrarClientes() {
        val texto = etBuscar.text.toString().lowercase()
        val estadoSeleccionado = spinnerEstado.selectedItem.toString()
        val planSeleccionado = spinnerPlan.selectedItem.toString().lowercase()

        val filtrados = listaCompletaClientes.filter { cliente ->
            val coincideTexto =
                cliente.nombre.lowercase().contains(texto) ||
                        cliente.apellidos.lowercase().contains(texto) ||
                        (cliente.correo?.lowercase()?.contains(texto) ?: false) ||
                        (cliente.telefono?.contains(texto) ?: false) ||
                        (cliente.direccion?.lowercase()?.contains(texto) ?: false)

            val coincideEstado = when (estadoSeleccionado.lowercase()) {
                "activo" -> cliente.activo == 1
                "inactivo" -> cliente.activo == 0
                else -> true
            }

            val coincidePlan = when (planSeleccionado) {
                "mensual" -> cliente.plan_contratado.lowercase() == "mensual"
                "trimestral" -> cliente.plan_contratado.lowercase() == "trimestral"
                "anual" -> cliente.plan_contratado.lowercase() == "anual"
                else -> true
            }

            coincideTexto && coincideEstado && coincidePlan
        }

        adapter.actualizarLista(filtrados)
    }

    private fun editarCliente(cliente: Cliente) {
        val intent = Intent(this, EditarClienteActivity::class.java)
        intent.putExtra("clienteEditarId", cliente.id_cliente)
        startActivity(intent)
    }
}