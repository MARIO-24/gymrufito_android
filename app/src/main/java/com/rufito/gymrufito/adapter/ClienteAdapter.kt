package com.rufito.gymrufito.ui

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.rufito.gymrufito.R
import com.rufito.gymrufito.model.Cliente

class ClienteAdapter(
    private val context: Context,
    private val clientes: MutableList<Cliente>,
    private val onDelete: (Cliente) -> Unit
) : RecyclerView.Adapter<ClienteAdapter.ClienteViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClienteViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cliente, parent, false)
        return ClienteViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: ClienteViewHolder, position: Int) {
        val cliente = clientes[position]

        holder.tvNombre.text = "${cliente.nombre} ${cliente.apellidos}"
        holder.tvCorreo.text = cliente.correo ?: "Sin correo"
        holder.tvActivo.text = if (cliente.activo == 1) "Activo" else "Inactivo"
        holder.tvPlan.text = "Plan: ${cliente.plan_contratado}" // <-- NUEVO

        // Color según activo/inactivo
        holder.tvActivo.setTextColor(
            if (cliente.activo == 1)
                holder.itemView.context.getColor(android.R.color.holo_green_dark)
            else
                holder.itemView.context.getColor(android.R.color.holo_red_dark)
        )

        // BOTÓN EDITAR
        holder.btnEditar.setOnClickListener {
            val intent = Intent(context, EditarClienteActivity::class.java)
            intent.putExtra("clienteEditarId", cliente.id_cliente)
            context.startActivity(intent)
        }

        // BOTÓN ELIMINAR
        holder.btnEliminar.setOnClickListener { onDelete(cliente) }
    }

    override fun getItemCount(): Int = clientes.size

    fun actualizarLista(nuevaLista: List<Cliente>) {
        clientes.clear()
        clientes.addAll(nuevaLista)
        notifyDataSetChanged()
    }

    fun agregarALaLista(nuevosClientes: List<Cliente>) {
        val posicionInicio = clientes.size
        clientes.addAll(nuevosClientes)
        notifyItemRangeInserted(posicionInicio, nuevosClientes.size)
    }

    class ClienteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvCorreo: TextView = itemView.findViewById(R.id.tvCorreo)
        val tvActivo: TextView = itemView.findViewById(R.id.tvActivo)
        val tvPlan: TextView = itemView.findViewById(R.id.tvPlan) // <-- NUEVO
        val btnEditar: Button = itemView.findViewById(R.id.btnEditar)
        val btnEliminar: Button = itemView.findViewById(R.id.btnEliminar)
    }
}