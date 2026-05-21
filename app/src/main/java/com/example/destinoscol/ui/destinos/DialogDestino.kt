package com.example.destinoscol.ui.destinos

import android.app.Dialog
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.example.destinoscol.data.model.Destino
import com.example.destinoscol.data.repository.DestinoRepository
import com.example.destinoscol.databinding.DialogDestinoBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.launch

class DialogDestino(
    private val destino: Destino?,
    private val onSuccess: () -> Unit
) : DialogFragment(), OnMapReadyCallback {

    private lateinit var binding: DialogDestinoBinding
    private var mapa: GoogleMap? = null

    // Coordenadas por defecto: centro de Colombia
    private var latSeleccionada: Double = 4.5709
    private var lonSeleccionada: Double = -74.2973

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = DialogDestinoBinding.inflate(layoutInflater)

        val dialog = Dialog(requireContext())
        dialog.setContentView(binding.root)

        // Ancho casi completo de pantalla
        dialog.window?.setLayout(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.MATCH_PARENT
        )

        // Si es edición, prellenar campos y coordenadas
        if (destino != null) {
            binding.etNombre.setText(destino.nombre)
            binding.etDepartamento.setText(destino.departamento)
            latSeleccionada = destino.latitud
            lonSeleccionada = destino.longitud
        }

        // Inicializar el MapView
        binding.mapViewDialog.onCreate(savedInstanceState)
        binding.mapViewDialog.getMapAsync(this)

        binding.btnGuardar.setOnClickListener { guardar() }

        return dialog
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mapa = googleMap

        val posicion = LatLng(latSeleccionada, lonSeleccionada)
        mapa?.moveCamera(CameraUpdateFactory.newLatLngZoom(posicion, 5f))

        // Si es edición mostrar marcador existente
        if (destino != null) {
            mapa?.addMarker(MarkerOptions().position(posicion)
                .title(destino.nombre))
            actualizarTextoCoordenadas()
        }

        // Toque en mapa para seleccionar ubicación
        mapa?.setOnMapClickListener { latLng ->
            mapa?.clear()
            mapa?.addMarker(MarkerOptions().position(latLng))
            latSeleccionada = latLng.latitude
            lonSeleccionada = latLng.longitude
            actualizarTextoCoordenadas()
        }
    }

    private fun actualizarTextoCoordenadas() {
        val texto = "📍 Lat: ${"%.4f".format(latSeleccionada)}, " +
                "Lon: ${"%.4f".format(lonSeleccionada)}"
        binding.txtCoordenadas.text = texto
    }

    private fun guardar() {
        val nombre = binding.etNombre.text.toString().trim()
        val departamento = binding.etDepartamento.text.toString().trim()

        if (nombre.isEmpty() || departamento.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Completa todos los campos",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        lifecycleScope.launch {
            try {
                if (destino == null) {
                    DestinoRepository.crearDestino(
                        Destino(
                            nombre = nombre,
                            departamento = departamento,
                            latitud = latSeleccionada,
                            longitud = lonSeleccionada
                        )
                    )
                } else {
                    DestinoRepository.actualizarDestino(
                        destino.copy(
                            nombre = nombre,
                            departamento = departamento,
                            latitud = latSeleccionada,
                            longitud = lonSeleccionada
                        )
                    )
                }
                onSuccess()
                dismiss()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    e.message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Ciclo de vida del MapView — obligatorio
    override fun onResume() {
        super.onResume()
        binding.mapViewDialog.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapViewDialog.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.mapViewDialog.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        binding.mapViewDialog.onLowMemory()
    }
}