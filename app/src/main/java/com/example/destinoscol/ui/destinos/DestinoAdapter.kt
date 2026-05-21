package com.example.destinoscol.ui.destinos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.destinoscol.data.model.Destino
import com.example.destinoscol.databinding.ItemDestinoBinding

class DestinoAdapter(
    private var lista: List<Destino>,
    private val onEditar: (Destino) -> Unit,
    private val onEliminar: (Destino) -> Unit
) : RecyclerView.Adapter<DestinoAdapter.ViewHolder>() {

    private var rol: String = "viajero"

    fun setRol(nuevoRol: String) {
        rol = nuevoRol
    }

    inner class ViewHolder(
        val binding: ItemDestinoBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemDestinoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount() = lista.size

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val destino = lista[position]
        holder.binding.txtNombre.text = destino.nombre
        holder.binding.txtDepartamento.text = destino.departamento

        // Mostrar botones solo a coordinador y guia
        val puedeEditar = rol == "coordinador" || rol == "guia"
        holder.binding.btnEditar.visibility =
            if (puedeEditar) View.VISIBLE else View.GONE

        // Solo coordinador puede eliminar
        holder.binding.btnEliminar.visibility =
            if (rol == "coordinador") View.VISIBLE else View.GONE

        holder.binding.btnEditar.setOnClickListener {
            onEditar(destino)
        }
        holder.binding.btnEliminar.setOnClickListener {
            onEliminar(destino)
        }
    }

    fun actualizarLista(nueva: List<Destino>) {
        lista = nueva
        notifyDataSetChanged()
    }
}