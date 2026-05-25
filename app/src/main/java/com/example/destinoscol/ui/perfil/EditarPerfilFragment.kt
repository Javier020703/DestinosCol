package com.example.destinoscol.ui.perfil

import android.Manifest
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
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
    private var archivoCamara: File? = null

    // =========================================
    // GALERÍA
    // =========================================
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

    // =========================================
    // CÁMARA
    // =========================================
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

    // =========================================
    // PERMISO CÁMARA
    // =========================================
    private val permisoCamaraLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->

        if (concedido) {

            abrirCamaraInterna()

        } else {

            Toast.makeText(
                requireContext(),
                "Permiso de cámara denegado",
                Toast.LENGTH_SHORT
            ).show()

        }

    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentEditarPerfilBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root

    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(view, savedInstanceState)

        cargarDatos()
        eventos()

    }

    // =========================================
    // CARGAR DATOS
    // =========================================
    private fun cargarDatos() {

        lifecycleScope.launch {

            try {

                val userId = SupabaseManager.client.auth
                    .currentUserOrNull()?.id
                    ?: return@launch

                val usuario = repo.obtenerUsuario(userId)

                binding.etNames.setText(usuario.nombres)
                binding.etLastNames.setText(usuario.apellidos)
                binding.etEmail.setText(usuario.correo)

                if (!usuario.foto_url.isNullOrEmpty()) {

                    binding.imgEditProfile.clearColorFilter()

                    binding.imgEditProfile.load(
                        usuario.foto_url + "?t=${System.currentTimeMillis()}"
                    ) {
                        transformations(CircleCropTransformation())
                    }

                }

            } catch (_: Exception) {
            }

        }

    }

    // =========================================
    // EVENTOS
    // =========================================
    private fun eventos() {

        binding.framefoto.setOnClickListener {
            mostrarOpcionesFoto()
        }

        binding.btnSaveChanges.setOnClickListener {
            guardar()
        }

    }

    // =========================================
    // DIALOGO FOTO
    // =========================================
    private fun mostrarOpcionesFoto() {

        AlertDialog.Builder(requireContext())
            .setTitle("Seleccionar foto")
            .setItems(arrayOf("Cámara", "Galería")) { _, which ->

                when (which) {

                    0 -> abrirCamara()

                    1 -> {
                        galeriaLauncher.launch("image/*")
                    }

                }

            }
            .show()

    }

    // =========================================
    // ABRIR CÁMARA
    // =========================================
    private fun abrirCamara() {

        if (
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            abrirCamaraInterna()

        } else {

            permisoCamaraLauncher.launch(
                Manifest.permission.CAMERA
            )

        }

    }

    // =========================================
    // CÁMARA INTERNA
    // =========================================
    private fun abrirCamaraInterna() {

        archivoCamara = File(
            requireContext().cacheDir,
            "foto_perfil_${System.currentTimeMillis()}.jpg"
        )

        uriCamara = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            archivoCamara!!
        )

        camaraLauncher.launch(uriCamara)

    }

    // =========================================
    // GUARDAR
    // =========================================
    private fun guardar() {

        val nombres = binding.etNames.text.toString().trim()
        val apellidos = binding.etLastNames.text.toString().trim()
        val correo = binding.etEmail.text.toString().trim()

        if (
            nombres.isEmpty() ||
            apellidos.isEmpty() ||
            correo.isEmpty()
        ) {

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
                    .currentUserOrNull()?.id
                    ?: return@launch

                var fotoUrlFinal: String? = null

                // =========================================
                // SUBIR FOTO
                // =========================================
                if (fotoUri != null) {

                    val bytes = if (
                        archivoCamara != null &&
                        fotoUri == uriCamara
                    ) {

                        archivoCamara!!.readBytes()

                    } else {

                        requireContext()
                            .contentResolver
                            .openInputStream(fotoUri!!)
                            ?.readBytes()

                    } ?: return@launch

                    val nombreArchivo =
                        "avatar_${userId}_${System.currentTimeMillis()}.jpg"

                    SupabaseManager.client.storage
                        .from("avatars")
                        .upload(nombreArchivo, bytes) {
                            upsert = true
                        }

                    fotoUrlFinal = SupabaseManager.client.storage
                        .from("avatars")
                        .publicUrl(nombreArchivo) +
                            "?t=${System.currentTimeMillis()}"

                }

                // =========================================
                // UPDATE PERFIL
                // =========================================
                val updateMap = mutableMapOf(
                    "nombres" to nombres,
                    "apellidos" to apellidos,
                    "correo" to correo
                )

                if (fotoUrlFinal != null) {
                    updateMap["foto_url"] = fotoUrlFinal
                }

                SupabaseManager.client
                    .from("usuarios")
                    .update(updateMap) {

                        filter {
                            eq("id", userId)
                        }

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