package com.rufito.gymrufito.ui

import android.os.Bundle
import android.util.Patterns
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.rufito.gymrufito.R
import com.rufito.gymrufito.model.Cliente
import com.rufito.gymrufito.model.ClienteRequest
import com.rufito.gymrufito.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

class EditarClienteActivity : AppCompatActivity() {

    private lateinit var btnGuardar: Button
    private lateinit var btnCancelar: Button
    private lateinit var etNombre: EditText
    private lateinit var etApellidos: EditText
    private lateinit var etFechaNacimiento: EditText
    private lateinit var spinnerPlan: Spinner
    private lateinit var etDireccion: EditText
    private lateinit var etTelefono: EditText
    private lateinit var etCorreo: EditText
    private lateinit var switchActivo: Switch

    private val viewModel: MainViewModel by viewModels()
    private var clienteEditar: Cliente? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_cliente)

        // Inicializar vistas
        btnGuardar = findViewById(R.id.btnGuardar)
        btnCancelar = findViewById(R.id.btnCancelar)
        etNombre = findViewById(R.id.etNombre)
        etApellidos = findViewById(R.id.etApellidos)
        etFechaNacimiento = findViewById(R.id.etFechaNacimiento)
        spinnerPlan = findViewById(R.id.spinnerPlan)
        etDireccion = findViewById(R.id.etDireccion)
        etTelefono = findViewById(R.id.etTelefono)
        etCorreo = findViewById(R.id.etCorreo)
        switchActivo = findViewById(R.id.switchActivo)

        // Spinner planes
        val planes = resources.getStringArray(R.array.planes_array)
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_item, planes)
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPlan.adapter = adapterSpinner

        // Cliente a editar
        val clienteId = intent.getIntExtra("clienteEditarId", -1)
        if (clienteId != -1) {
            // Observar LiveData de clientes
            viewModel.clientes.observe(this) { clientes ->
                val cliente = clientes.find { it.id_cliente == clienteId }
                cliente?.let {
                    clienteEditar = it
                    llenarFormulario(it)
                }
            }
            // Asegurarse de cargar clientes si aún no se han cargado
            viewModel.cargarClientes()
        }

        // Botones
        btnGuardar.setOnClickListener { guardarCambios() }
        btnCancelar.setOnClickListener { finish() }
    }

    private fun llenarFormulario(cliente: Cliente) {
        etNombre.setText(cliente.nombre)
        etApellidos.setText(cliente.apellidos)
        etFechaNacimiento.setText(cliente.fecha_nacimiento)
        etDireccion.setText(cliente.direccion)
        etTelefono.setText(cliente.telefono)
        etCorreo.setText(cliente.correo)

        val adapter = spinnerPlan.adapter as ArrayAdapter<String>
        val index = adapter.getPosition(cliente.plan_contratado)
        spinnerPlan.setSelection(if (index != -1) index else 0)

        switchActivo.isChecked = cliente.activo == 1
    }

    private fun guardarCambios() {
        if (clienteEditar == null) return

        val nombre = etNombre.text.toString()
        val apellidos = etApellidos.text.toString()
        val fechaNacimientoInput = etFechaNacimiento.text.toString()
        val planContratado = spinnerPlan.selectedItem.toString()
        val direccion = etDireccion.text.toString()
        val telefono = etTelefono.text.toString()
        val correoInput = etCorreo.text.toString()
        val activo = if (switchActivo.isChecked) 1 else 0

        if (nombre.isEmpty() || apellidos.isEmpty() || fechaNacimientoInput.isEmpty() ||
            planContratado.isEmpty() || direccion.isEmpty() || telefono.isEmpty() || correoInput.isEmpty()
        ) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val correo = if (Patterns.EMAIL_ADDRESS.matcher(correoInput).matches()) correoInput else null
        if (correo == null) {
            Toast.makeText(this, "Correo inválido", Toast.LENGTH_SHORT).show()
            return
        }

        val fechaNacimiento = try {
            val sdfInput = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
            val sdfOutput = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdfInput.parse(fechaNacimientoInput)
            sdfOutput.format(date!!)
        } catch (e: Exception) {
            fechaNacimientoInput.replace("/", "-")
        }

        val clienteRequest = ClienteRequest(
            nombre, apellidos, fechaNacimiento, planContratado,
            telefono, correo, direccion, activo
        )

        viewModel.editarCliente(clienteEditar!!, clienteRequest)
        finish()
    }
}