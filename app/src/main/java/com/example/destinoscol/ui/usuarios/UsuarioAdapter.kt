package com.example.destinoscol.ui.usuarios

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.destinoscol.data.model.Usuario
import com.example.destinoscol.databinding.ItemUsuarioBinding

class UsuarioAdapter(
    private var lista: List<Usuario>,
    private val onCambiarRol: (Usuario, String) -> Unit
) : RecyclerView.Adapter<UsuarioAdapter.ViewHolder>() {

    inner class ViewHolder(
        val binding: ItemUsuarioBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int
    ): ViewHolder {
        val binding = ItemUsuarioBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount() = lista.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val usuario = lista[position]
        holder.binding.txtNombreUsuario.text =
            "${usuario.nombres} ${usuario.apellidos}"
        holder.binding.txtCorreoUsuario.text = usuario.correo
        holder.binding.txtRolUsuario.text = "Rol actual: ${usuario.rol}"

        holder.binding.btnHacerCoordinador.setOnClickListener {
            onCambiarRol(usuario, "coordinador")
        }
        holder.binding.btnHacerGuia.setOnClickListener {
            onCambiarRol(usuario, "guia")
        }
        holder.binding.btnHacerViajero.setOnClickListener {
            onCambiarRol(usuario, "viajero")
        }
    }

    fun actualizarLista(nueva: List<Usuario>) {
        lista = nueva
        notifyDataSetChanged()
    }
}