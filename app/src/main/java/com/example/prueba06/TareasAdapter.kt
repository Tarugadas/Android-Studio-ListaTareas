package com.example.prueba06

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TareasAdapter(
    private val listaTareas: MutableList<Tarea>,
    private val onCambioEstado: (Int, Boolean) -> Unit,
    private val onEliminar: (Int) -> Unit
) : RecyclerView.Adapter<TareasAdapter.TareaViewHolder>() {

    class TareaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitulo: TextView = itemView.findViewById(R.id.tvTituloTarea)
        val tvFechaHora: TextView = itemView.findViewById(R.id.tvFechaHora)
        val cbTerminada: CheckBox = itemView.findViewById(R.id.cbTerminada)
        val btnEliminar: ImageButton = itemView.findViewById(R.id.btnEliminar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TareaViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tarea, parent, false)
        return TareaViewHolder(vista)
    }

    override fun onBindViewHolder(holder: TareaViewHolder, position: Int) {
        val tarea = listaTareas[position]
        holder.tvTitulo.text = tarea.titulo

        // Mostrar fecha/hora si existe
        if (tarea.fechaHora.isNotEmpty()) {
            holder.tvFechaHora.visibility = View.VISIBLE
            holder.tvFechaHora.text = tarea.fechaHora
        } else {
            holder.tvFechaHora.visibility = View.GONE
        }

        // Estado del CheckBox sin disparar el listener automáticamente
        holder.cbTerminada.setOnCheckedChangeListener(null)
        holder.cbTerminada.isChecked = tarea.esTerminada

        // Tachar texto si está terminada
        if (tarea.esTerminada) {
            holder.tvTitulo.paintFlags = holder.tvTitulo.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.tvTitulo.paintFlags = holder.tvTitulo.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        holder.cbTerminada.setOnCheckedChangeListener { _, isChecked ->
            onCambioEstado(holder.adapterPosition, isChecked)
        }

        holder.btnEliminar.setOnClickListener {
            onEliminar(holder.adapterPosition)
        }
    }

    override fun getItemCount(): Int = listaTareas.size
}