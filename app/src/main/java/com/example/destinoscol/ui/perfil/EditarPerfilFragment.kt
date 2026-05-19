package com.example.destinoscol.ui.perfil

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.transform.CircleCropTransformation
import com.example.destinoscol.data.remote.SupabaseManager
import com.example.destinoscol.data.repository.UsuarioRepository
import com.example.destinoscol.databinding.FragmentEditarPerfilBinding
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.launch
import java.io.File

class EditarPerfilFragment : Fragment() {

    private var _binding: FragmentEditarPerfilBinding? = null
    private val binding get() = _binding!!
    private val repo = UsuarioRepository()
    private var fotoUri: Uri? = null
    private var uriCamara: Uri? = null

    private val galeriaLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            fotoUri = it
            binding.imgEditProfile.clearColorFilter()
            binding.imgEditProfile.load(it) {
                transformations(CircleCropTransformation())
            }
        }
    }

    private val camaraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { ok ->
        if (ok) {
            fotoUri = uriCamara
            binding.imgEditProfile.clearColorFilter()
            binding.imgEditProfile.load(uriCamara) {
                transformations(CircleCropTransformation())
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditarPerfilBinding.inflate(
            inflater, container, false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cargarDatos()
        eventos()
    }

    private fun cargarDatos() {
        lifecycleScope.launch {
            try {
                val userId = SupabaseManager.client.auth
                    .currentUserOrNull()?.id ?: return@launch
                val usuario = repo.obtenerUsuario(userId)
                binding.etNames.setText(usuario.nombres)
                binding.etLastNames.setText(usuario.apellidos)
                binding.etEmail.setText(usuario.correo)
                if (!usuario.foto_url.isNullOrEmpty()) {
                    binding.imgEditProfile.clearColorFilter()
                    binding.imgEditProfile.load(usuario.foto_url) {
                        transformations(CircleCropTransformation())
                    }
                }
            } catch (e: Exception) { /* ignorar */ }
        }
    }

    private fun eventos() {
        binding.framefoto.setOnClickListener {
            mostrarOpcionesFoto()
        }
        binding.btnSaveChanges.setOnClickListener {
            guardar()
        }
    }

    private fun mostrarOpcionesFoto() {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Seleccionar foto")
            .setItems(arrayOf("Cámara", "Galería")) { _, which ->
                when (which) {
                    0 -> abrirCamara()
                    1 -> galeriaLauncher.launch("image/*")
                }
            }.show()
    }

    private fun abrirCamara() {
        val archivo = File(
            requireContext().cacheDir,
            "foto_perfil_${System.currentTimeMillis()}.jpg"
        )
        uriCamara = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            archivo
        )
        camaraLauncher.launch(uriCamara)
    }

    private fun guardar() {
        val nombres = binding.etNames.text.toString().trim()
        val apellidos = binding.etLastNames.text.toString().trim()
        val correo = binding.etEmail.text.toString().trim()

        if (nombres.isEmpty() || apellidos.isEmpty() || correo.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Completa todos los campos",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        lifecycleScope.launch {
            try {
                val userId = SupabaseManager.client.auth
                    .currentUserOrNull()?.id ?: return@launch

                var fotoUrlFinal: String? = null

                if (fotoUri != null) {
                    val bytes = requireContext().contentResolver
                        .openInputStream(fotoUri!!)?.readBytes()
                        ?: return@launch

                    val nombreArchivo = "avatar_$userId.jpg"

                    SupabaseManager.client.storage
                        .from("avatars")
                        .upload(nombreArchivo, bytes) {
                            upsert = true
                        }

                    fotoUrlFinal = SupabaseManager.client.storage
                        .from("avatars")
                        .publicUrl(nombreArchivo)
                }

                // UPDATE con mutableMapOf
                val updateMap = mutableMapOf(
                    "nombres" to nombres,
                    "apellidos" to apellidos,
                    "correo" to correo
                )
                if (fotoUrlFinal != null) {
                    updateMap["foto_url"] = fotoUrlFinal!!
                }

                SupabaseManager.client
                    .from("usuarios")
                    .update(updateMap) {
                        filter { eq("id", userId) }
                    }

                Toast.makeText(
                    requireContext(),
                    "✅ Perfil actualizado",
                    Toast.LENGTH_SHORT
                ).show()
                parentFragmentManager.popBackStack()

            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
                e.printStackTrace()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}