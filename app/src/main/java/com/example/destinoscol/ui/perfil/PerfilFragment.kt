package com.example.destinoscol.ui.perfil

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.transform.CircleCropTransformation
import com.example.destinoscol.R
import com.example.destinoscol.data.remote.SupabaseManager
import com.example.destinoscol.data.repository.UsuarioRepository
import com.example.destinoscol.databinding.FragmentPerfilBinding
import com.example.destinoscol.ui.auth.LoginActivity
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

class PerfilFragment : Fragment() {

    private var _binding: FragmentPerfilBinding? = null
    private val binding get() = _binding!!
    private val repo = UsuarioRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPerfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cargarPerfil()
        eventos()
    }

    override fun onResume() {
        super.onResume()
        // Recarga al volver de editar (sin caché)
        cargarPerfil()
    }

    private fun cargarPerfil() {
        lifecycleScope.launch {
            try {
                val userId = SupabaseManager.client.auth
                    .currentUserOrNull()?.id ?: return@launch
                val usuario = repo.obtenerUsuario(userId)

                binding.txtUserName.text =
                    "${usuario.nombres} ${usuario.apellidos}"
                binding.txtUserEmail.text = usuario.correo

                val rolEmoji = when (usuario.rol) {
                    "coordinador" -> "🌍 Coordinador"
                    "guia" -> "🧭 Guía"
                    else -> "✈️ Viajero"
                }
                // Busca el TextView del rol en tu layout y asígnale esto:
                // binding.txtRol.text = rolEmoji

                if (!usuario.foto_url.isNullOrEmpty()) {
                    binding.imgProfile.load(usuario.foto_url) {
                        crossfade(true)
                        transformations(CircleCropTransformation())
                        // Sin caché
                        memoryCacheKey(System.currentTimeMillis().toString())
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(),
                    e.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun eventos() {
        binding.btnEditProfile.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.contenedor, EditarPerfilFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.btnLogout.setOnClickListener {
            lifecycleScope.launch {
                SupabaseManager.client.auth.signOut()
                startActivity(Intent(requireContext(), LoginActivity::class.java))
                requireActivity().finish()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}