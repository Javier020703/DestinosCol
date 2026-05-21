package com.example.destinoscol.ui.destinos

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.destinoscol.data.model.Destino
import com.example.destinoscol.data.remote.SupabaseManager
import com.example.destinoscol.data.repository.DestinoRepository
import com.example.destinoscol.data.repository.UsuarioRepository
import com.example.destinoscol.databinding.FragmentDestinosBinding
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

class DestinosFragment : Fragment() {

    private var _binding: FragmentDestinosBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: DestinoAdapter
    private var listaCompleta = mutableListOf<Destino>()
    private var rolUsuario = "viajero"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDestinosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarRecycler()
        cargarRolYDestinos()
        eventos()
    }

    private fun configurarRecycler() {
        adapter = DestinoAdapter(
            emptyList(),
            onEditar = { mostrarDialogo(it) },
            onEliminar = { eliminarDestino(it) }
        )
        binding.recyclerDestinos.layoutManager =
            LinearLayoutManager(requireContext())
        binding.recyclerDestinos.adapter = adapter
    }

    private fun cargarRolYDestinos() {
        lifecycleScope.launch {
            try {
                val userId = SupabaseManager.client.auth
                    .currentUserOrNull()?.id ?: return@launch
                val usuario = UsuarioRepository().obtenerUsuario(userId)
                rolUsuario = usuario.rol

                // Mostrar u ocultar botón crear según rol
                val puedeEditar = rolUsuario == "coordinador" ||
                        rolUsuario == "guia"
                binding.btnCrear.visibility =
                    if (puedeEditar) View.VISIBLE else View.GONE

                cargarDestinos()
            } catch (e: Exception) {
                cargarDestinos()
            }
        }
    }

    private fun eventos() {
        binding.btnCrear.setOnClickListener {
            mostrarDialogo(null)
        }

        binding.etBuscar.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int,
                    count: Int, after: Int
                ) {}
                override fun onTextChanged(
                    s: CharSequence?, start: Int,
                    before: Int, count: Int
                ) { filtrar(s.toString()) }
                override fun afterTextChanged(s: Editable?) {}
            }
        )
    }

    private fun cargarDestinos() {
        lifecycleScope.launch {
            try {
                val destinos = DestinoRepository.obtenerDestinos()
                listaCompleta.clear()
                listaCompleta.addAll(destinos)
                // Pasar el rol al adapter para ocultar botones
                adapter.setRol(rolUsuario)
                adapter.actualizarLista(listaCompleta)
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    e.message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun mostrarDialogo(destino: Destino?) {
        val dialog = DialogDestino(destino) { cargarDestinos() }
        dialog.show(parentFragmentManager, "dialog")
    }

    private fun eliminarDestino(destino: Destino) {
        lifecycleScope.launch {
            try {
                DestinoRepository.eliminarDestino(destino.id!!)
                cargarDestinos()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    e.message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun filtrar(texto: String) {
        val filtrada = listaCompleta.filter {
            it.nombre.contains(texto, ignoreCase = true)
        }
        adapter.actualizarLista(filtrada)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}