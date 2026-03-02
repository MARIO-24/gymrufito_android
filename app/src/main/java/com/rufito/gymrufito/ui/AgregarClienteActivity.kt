package com.rufito.gymrufito.ui

import android.app.DatePickerDialog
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

class AgregarClienteActivity : AppCompatActivity() {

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
        setContentView(R.layout.activity_agregar_cliente)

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
        val adapterSpinner = ArrayAdapter.createFromResource(
            this, R.array.planes_array, android.R.layout.simple_spinner_item
        )
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPlan.adapter = adapterSpinner

        // DatePicker para fecha de nacimiento
        etFechaNacimiento.setOnClickListener { mostrarDatePicker() }

        // Revisar si es edición
        val clienteId = intent.getIntExtra("clienteEditarId", -1)
        if (clienteId != -1) {
            viewModel.clientes.observe(this) { clientes ->
                clienteEditar = clientes.find { it.id_cliente == clienteId }
                clienteEditar?.let { llenarFormulario(it) }
            }
        }

        btnGuardar.setOnClickListener { guardarCliente() }
        btnCancelar.setOnClickListener { finish() }
    }

    private fun llenarFormulario(cliente: Cliente) {
        etNombre.setText(cliente.nombre)
        etApellidos.setText(cliente.apellidos)
        etFechaNacimiento.setText(cliente.fecha_nacimiento)
        etDireccion.setText(cliente.direccion)
        etTelefono.setText(cliente.telefono)
        etCorreo.setText(cliente.correo)

        val index = (spinnerPlan.adapter as ArrayAdapter<String>).getPosition(cliente.plan_contratado)
        spinnerPlan.setSelection(if (index != -1) index else 0)

        switchActivo.isChecked = cliente.activo == 1
    }

    private fun mostrarDatePicker() {
        val calendar = Calendar.getInstance()
        val listener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            val mes = month + 1
            val fecha = String.format("%04d/%02d/%02d", year, mes, dayOfMonth)
            etFechaNacimiento.setText(fecha)
        }

        val datePicker = DatePickerDialog(
            this,
            listener,
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePicker.show()
    }

    private fun guardarCliente() {
        // Mantener datos originales si es edición
        val nombre = etNombre.text.toString().takeIf { it.isNotEmpty() } ?: clienteEditar?.nombre
        val apellidos = etApellidos.text.toString().takeIf { it.isNotEmpty() } ?: clienteEditar?.apellidos
        val fechaNacimientoInput = etFechaNacimiento.text.toString().takeIf { it.isNotEmpty() } ?: clienteEditar?.fecha_nacimiento
        val planContratado = spinnerPlan.selectedItem.toString().takeIf { it.isNotEmpty() } ?: clienteEditar?.plan_contratado
        val direccion = etDireccion.text.toString().takeIf { it.isNotEmpty() } ?: clienteEditar?.direccion
        val telefono = etTelefono.text.toString().takeIf { it.isNotEmpty() } ?: clienteEditar?.telefono
        val correoInput = etCorreo.text.toString().takeIf { it.isNotEmpty() } ?: clienteEditar?.correo

        // Validación al crear cliente
        if (clienteEditar == null) {
            if (nombre.isNullOrEmpty() || apellidos.isNullOrEmpty() || fechaNacimientoInput.isNullOrEmpty() ||
                planContratado.isNullOrEmpty() || direccion.isNullOrEmpty() || telefono.isNullOrEmpty() || correoInput.isNullOrEmpty()
            ) {
                Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show()
                return
            }
        }

        val correo = if (correoInput != null && Patterns.EMAIL_ADDRESS.matcher(correoInput).matches()) correoInput else null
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
            fechaNacimientoInput!!.replace("/", "-")
        }

        val activo = if (clienteEditar != null) if (switchActivo.isChecked) 1 else 0 else 1

        val clienteRequest = ClienteRequest(
            nombre!!, apellidos!!, fechaNacimiento, planContratado!!,
            telefono, correo, direccion, activo
        )

        if (clienteEditar != null) {
            viewModel.editarCliente(clienteEditar!!, clienteRequest)
        } else {
            viewModel.crearCliente(clienteRequest)
        }

        finish()
    }
}