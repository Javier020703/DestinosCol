package com.example.destinoscol.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.destinoscol.data.remote.SupabaseManager
import com.example.destinoscol.data.repository.DestinoRepository
import com.example.destinoscol.data.repository.UsuarioRepository
import com.example.destinoscol.databinding.FragmentHomeBinding
import com.example.destinoscol.ui.destinos.DestinoAdapter
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: DestinoAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        configurarRecycler()
        cargarUsuario()
        cargarDestinosDestacados()
    }

    private fun cargarUsuario() {
        lifecycleScope.launch {
            try {
                val userId = SupabaseManager.client.auth
                    .currentUserOrNull()?.id ?: return@launch

                val usuario = UsuarioRepository()
                    .obtenerUsuario(userId)

                binding.tvNombre.text =
                    "${usuario.nombres} ${usuario.apellidos}"

                binding.tvRol.text = when (usuario.rol) {
                    "coordinador" -> " Coordinador"
                    "guia" -> " Guía"
                    else -> " Viajero"
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun configurarRecycler() {

        adapter = DestinoAdapter(
            emptyList(),
            onEditar = {},
            onEliminar = {}
        )

        // Oculta botones editar/eliminar
        adapter.setRol("viajero")

        binding.recyclerDestinos.layoutManager =
            LinearLayoutManager(requireContext())

        binding.recyclerDestinos.adapter = adapter
    }

    private fun cargarDestinosDestacados() {

        lifecycleScope.launch {
            try {

                val destinos = DestinoRepository.obtenerDestinos()

                // Seleccionar 3 destinos aleatorios
                val destacados = destinos
                    .shuffled()
                    .take(3)

                adapter.actualizarLista(destacados)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}