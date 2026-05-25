package com.example.destinoscol.ui.mapa

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.destinoscol.R
import com.example.destinoscol.data.model.Destino
import com.example.destinoscol.data.repository.DestinoRepository
import com.example.destinoscol.databinding.FragmentMapaBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.launch
import kotlin.math.*
import android.util.Log

class MapaFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentMapaBinding? = null
    private val binding get() = _binding!!
    private lateinit var mapa: GoogleMap
    private lateinit var fusedClient: FusedLocationProviderClient

    private val permisosLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        if (permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            iniciarMapa()
        } else {
            Toast.makeText(requireContext(),
                "Permiso de ubicación necesario", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fusedClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        val mapFragment = childFragmentManager
            .findFragmentById(R.id.mapView) as SupportMapFragment
        mapFragment.getMapAsync(this)

        verificarPermisos()
    }

    private fun verificarPermisos() {
        val fino = ContextCompat.checkSelfPermission(
            requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
        val grueso = ContextCompat.checkSelfPermission(
            requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION)

        if (fino == PackageManager.PERMISSION_GRANTED &&
            grueso == PackageManager.PERMISSION_GRANTED) {
            iniciarMapa()
        } else {
            permisosLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {

        Log.d("MAPA", "MAPA LISTO")

        mapa = googleMap

        mapa.mapType = GoogleMap.MAP_TYPE_NORMAL

        iniciarMapa()
    }

    private fun iniciarMapa() {
        if (!::mapa.isInitialized) return
        val fino = ContextCompat.checkSelfPermission(
            requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
        if (fino != PackageManager.PERMISSION_GRANTED) return

        // Primero intentar lastLocation
        fusedClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                mostrarMapaConUbicacion(location.latitude, location.longitude)
            } else {
                // Si lastLocation es null, solicitar ubicación actual
                val locationRequest = com.google.android.gms.location.LocationRequest
                    .Builder(1000L)
                    .setMaxUpdates(1)
                    .build()

                val callback = object : com.google.android.gms.location.LocationCallback() {
                    override fun onLocationResult(
                        result: com.google.android.gms.location.LocationResult
                    ) {
                        val loc = result.lastLocation
                        if (loc != null) {
                            mostrarMapaConUbicacion(loc.latitude, loc.longitude)
                        } else {
                            // Usar Bogotá como fallback
                            mostrarMapaConUbicacion(4.7110, -74.0721)
                        }
                        fusedClient.removeLocationUpdates(this)
                    }
                }

                fusedClient.requestLocationUpdates(
                    locationRequest,
                    callback,
                    android.os.Looper.getMainLooper()
                )
            }
        }
    }

    private fun mostrarMapaConUbicacion(lat: Double, lon: Double) {

        Log.d("MAPA", "LAT: $lat")
        Log.d("MAPA", "LON: $lon")

        val miUbicacion = LatLng(lat, lon)

        mapa.addMarker(
            MarkerOptions()
                .position(miUbicacion)
                .title("Mi ubicación")
                .icon(BitmapDescriptorFactory
                    .defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
        )
        mapa.moveCamera(CameraUpdateFactory.newLatLngZoom(miUbicacion, 6f))

        lifecycleScope.launch {
            try {
                val destinos = DestinoRepository.obtenerDestinos()
                if (destinos.isEmpty()) return@launch

                var masCercano: Destino? = null
                var menorDistancia = Double.MAX_VALUE

                destinos.forEach { destino ->
                    val dist = haversine(
                        lat, lon,
                        destino.latitud, destino.longitud
                    )
                    if (dist < menorDistancia) {
                        menorDistancia = dist
                        masCercano = destino
                    }
                }

                destinos.forEach { destino ->
                    val pos = LatLng(destino.latitud, destino.longitud)
                    val esCercano = destino.id == masCercano?.id
                    mapa.addMarker(
                        MarkerOptions()
                            .position(pos)
                            .title(destino.nombre)
                            .snippet(destino.departamento)
                            .icon(BitmapDescriptorFactory.defaultMarker(
                                if (esCercano) BitmapDescriptorFactory.HUE_GREEN
                                else BitmapDescriptorFactory.HUE_RED
                            ))
                    )
                }

                masCercano?.let {
                    val km = String.format("%.1f", menorDistancia)
                    binding.cardCercano.visibility = View.VISIBLE
                    binding.txtNombreCercano.text = it.nombre
                    binding.txtDeptoCercano.text = it.departamento
                    binding.txtDistancia.text = "$km km"
                }

            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    e.message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Fórmula de Haversine
    private fun haversine(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) *
                cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)
        return r * 2 * atan2(sqrt(a), sqrt(1 - a))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}