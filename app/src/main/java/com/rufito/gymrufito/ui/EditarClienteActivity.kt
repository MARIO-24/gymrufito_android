package com.rufito.gymrufito.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.rufito.gymrufito.R
import com.rufito.gymrufito.model.Cliente
import com.rufito.gymrufito.model.ClienteRequest
import com.rufito.gymrufito.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

class EditarClienteActivity : AppCompatActivity() {

    private lateinit var etNombre: TextInputEditText
    private lateinit var etApellidos: TextInputEditText
    private lateinit var etFechaNacimiento: TextInputEditText
    private lateinit var spinnerPlan: androidx.appcompat.widget.AppCompatSpinner
    private lateinit var etDireccion: TextInputEditText
    private lateinit var etTelefono: TextInputEditText
    private lateinit var etCorreo: TextInputEditText
    private lateinit var switchActivo: androidx.appcompat.widget.SwitchCompat
    private lateinit var btnGuardar: com.google.android.material.button.MaterialButton
    private lateinit var btnCancelar: com.google.android.material.button.MaterialButton

    private val viewModel: MainViewModel by viewModels()
    private var clienteEditar: Cliente? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_cliente)

        etNombre = findViewById(R.id.etNombre)
        etApellidos = findViewById(R.id.etApellidos)
        etFechaNacimiento = findViewById(R.id.etFechaNacimiento)
        spinnerPlan = findViewById(R.id.spinnerPlan)
        etDireccion = findViewById(R.id.etDireccion)
        etTelefono = findViewById(R.id.etTelefono)
        etCorreo = findViewById(R.id.etCorreo)
        switchActivo = findViewById(R.id.switchActivo)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnCancelar = findViewById(R.id.btnCancelar)

        // Spinner planes
        val planes = resources.getStringArray(R.array.planes_array)
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_item, planes)
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPlan.adapter = adapterSpinner

        // DatePicker
        etFechaNacimiento.setOnClickListener { mostrarDatePicker() }

        val clienteId = intent.getIntExtra("clienteEditarId", -1)
        if (clienteId != -1) {
            viewModel.clientes.observe(this) { clientes ->
                val cliente = clientes.find { it.id_cliente == clienteId }
                cliente?.let {
                    clienteEditar = it
                    llenarFormulario(it)
                }
            }
            viewModel.cargarClientes()
        }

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

    private fun mostrarDatePicker() {
        val calendar = Calendar.getInstance()
        val listener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            val mes = month + 1
            val fecha = String.format("%04d/%02d/%02d", year, mes, dayOfMonth)
            etFechaNacimiento.setText(fecha)
        }

        DatePickerDialog(
            this,
            listener,
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun guardarCambios() {
        if (clienteEditar == null) return

        val nombre = etNombre.text.toString().trim()
        val apellidos = etApellidos.text.toString().trim()
        val fechaNacimientoInput = etFechaNacimiento.text.toString().trim()
        val planContratado = spinnerPlan.selectedItem.toString()
        val direccion = etDireccion.text.toString().trim()
        val telefono = etTelefono.text.toString().trim()
        val correoInput = etCorreo.text.toString().trim()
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