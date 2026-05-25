package com.example.destinoscol.ui.usuarios

import android.app.Dialog
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.example.destinoscol.data.model.Usuario
import com.example.destinoscol.data.remote.SupabaseManager
import com.example.destinoscol.databinding.FragmentEditarUsuarioDialogBinding
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch

class EditarUsuarioDialogFragment(
    private val usuario: Usuario,
    private val onUsuarioActualizado: () -> Unit
) : DialogFragment() {

    private lateinit var binding: FragmentEditarUsuarioDialogBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {

        binding = FragmentEditarUsuarioDialogBinding.inflate(layoutInflater)

        // CARGAR DATOS
        binding.etNombres.setText(usuario.nombres)
        binding.etApellidos.setText(usuario.apellidos)
        binding.etCorreo.setText(usuario.correo)

        // LISTA ROLES
        val roles = listOf(
            "guia",
            "coordinador",
            "viajero"
        )

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            roles
        )

        binding.spinnerRol.adapter = adapter

        // SELECCIONAR ROL ACTUAL
        val posicion = roles.indexOf(usuario.rol)

        if (posicion >= 0) {
            binding.spinnerRol.setSelection(posicion)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.setOnShowListener {

            val btnGuardar = dialog.getButton(Dialog.BUTTON_POSITIVE)

            btnGuardar.setOnClickListener {
                guardarCambios(dialog)
            }
        }

        return dialog
    }

    private fun guardarCambios(dialog: Dialog) {

        val nombres = binding.etNombres.text.toString().trim()
        val apellidos = binding.etApellidos.text.toString().trim()
        val correo = binding.etCorreo.text.toString().trim()
        val rol = binding.spinnerRol.selectedItem.toString()

        Log.d("EDITAR", "============")
        Log.d("EDITAR", "ID: ${usuario.id}")
        Log.d("EDITAR", "NOMBRES: $nombres")
        Log.d("EDITAR", "APELLIDOS: $apellidos")
        Log.d("EDITAR", "CORREO: $correo")
        Log.d("EDITAR", "ROL: $rol")
        Log.d("EDITAR", "============")

        lifecycleScope.launch {

            try {

                val response = SupabaseManager.client
                    .from("usuarios")
                    .update(
                        mapOf(
                            "nombres" to nombres,
                            "apellidos" to apellidos,
                            "correo" to correo,
                            "rol" to rol
                        )
                    ) {
                        filter {
                            eq("id", usuario.id!!)
                        }

                        select()
                    }

                Log.d("EDITAR", "UPDATE EJECUTADO")
                Log.d("EDITAR", "RESPUESTA: $response")

                Toast.makeText(
                    requireContext(),
                    "✅ Usuario actualizado",
                    Toast.LENGTH_SHORT
                ).show()

                // RECARGAR LISTADO
                onUsuarioActualizado.invoke()

                // CERRAR DIALOG
                dialog.dismiss()

            } catch (e: Exception) {

                Log.e("EDITAR", "ERROR UPDATE", e)

                Toast.makeText(
                    requireContext(),
                    "Error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}