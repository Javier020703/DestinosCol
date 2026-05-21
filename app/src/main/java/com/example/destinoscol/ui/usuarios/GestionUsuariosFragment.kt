package com.example.destinoscol.ui.usuarios

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.destinoscol.data.model.Usuario
import com.example.destinoscol.data.remote.SupabaseManager
import com.example.destinoscol.databinding.FragmentGestionUsuariosBinding
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch

class GestionUsuariosFragment : Fragment() {

    private var _binding: FragmentGestionUsuariosBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: UsuarioAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGestionUsuariosBinding.inflate(
            inflater, container, false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarRecycler()
        cargarUsuarios()
    }

    private fun configurarRecycler() {
        adapter = UsuarioAdapter(emptyList()) { usuario, nuevoRol ->
            cambiarRol(usuario, nuevoRol)
        }
        binding.recyclerUsuarios.layoutManager =
            LinearLayoutManager(requireContext())
        binding.recyclerUsuarios.adapter = adapter
    }

    private fun cargarUsuarios() {
        lifecycleScope.launch {
            try {
                val usuarios = SupabaseManager.client
                    .from("usuarios")
                    .select()
                    .decodeList<Usuario>()
                adapter.actualizarLista(usuarios)
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    e.message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun cambiarRol(usuario: Usuario, nuevoRol: String) {
        lifecycleScope.launch {
            try {
                SupabaseManager.client
                    .from("usuarios")
                    .update(mapOf("rol" to nuevoRol)) {
                        filter { eq("id", usuario.id!!) }
                    }
                Toast.makeText(
                    requireContext(),
                    "Rol actualizado a $nuevoRol",
                    Toast.LENGTH_SHORT
                ).show()
                cargarUsuarios()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    e.message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}