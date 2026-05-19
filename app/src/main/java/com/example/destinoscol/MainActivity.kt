package com.example.destinoscol

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.transform.CircleCropTransformation
import com.example.destinoscol.data.model.Usuario
import com.example.destinoscol.data.remote.SupabaseManager
import com.example.destinoscol.databinding.ActivityMainBinding
import com.example.destinoscol.ui.auth.LoginActivity
import com.example.destinoscol.ui.destinos.DestinosFragment
import com.example.destinoscol.ui.home.HomeFragment
import com.example.destinoscol.ui.mapa.MapaFragment
import com.example.destinoscol.ui.perfil.PerfilFragment
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        // Manejo de teclado virtual (Android 15+)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // IME insets para que el contenido no quede tapado por el teclado
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val navInsets = insets.getInsets(
                WindowInsetsCompat.Type.navigationBars()
            )
            view.setPadding(0, 0, 0, maxOf(imeInsets.bottom, navInsets.bottom))
            insets
        }

        configurarDrawer()
        cargarFragmentoInicio()
        validarRolYConfigurar()
    }

    private fun configurarDrawer() {

        // ABRIR DRAWER
        binding.btnMenu.setOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }

        // BOTTOM NAVIGATION
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.contenedor, HomeFragment())
                        .commit()
                    true
                }
                R.id.nav_destinos -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.contenedor, DestinosFragment())
                        .commit()
                    true
                }
                R.id.nav_mapa -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.contenedor, MapaFragment())
                        .commit()
                    true
                }
                R.id.nav_profile -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.contenedor, PerfilFragment())
                        .commit()
                    true
                }

                else -> false
            }
        }

        // NAVIGATION DRAWER
        binding.navigationView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inicio -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.contenedor, HomeFragment())
                        .commit()
                }
                R.id.nav_destinos -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.contenedor, DestinosFragment())
                        .commit()
                }
                R.id.nav_mapa -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.contenedor, MapaFragment())
                        .commit()
                }
                R.id.nav_profile -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.contenedor, PerfilFragment())
                        .commit()
                }
                R.id.nav_gestion_destinos -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.contenedor, DestinosFragment())
                        .commit()
                }
                R.id.nav_logout -> {
                    logout()
                }
                R.id.nav_gestion_usuarios -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.contenedor,
                            com.example.destinoscol.ui.usuarios.GestionUsuariosFragment())
                        .commit()
                }
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    private fun cargarFragmentoInicio() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.contenedor, HomeFragment())
            .commit()
    }

    private fun validarRolYConfigurar() {
        lifecycleScope.launch {
            try {
                val usuario = obtenerUsuarioCompleto()
                val rol = usuario?.rol ?: "viajero"

                // Configurar visibilidad del menú drawer según rol
                val menu = binding.navigationView.menu
                menu.findItem(R.id.nav_gestion_destinos).isVisible =
                    rol == "coordinador" || rol == "guia"
                menu.findItem(R.id.nav_gestion_usuarios).isVisible =
                    rol == "coordinador"

                // Actualizar header del drawer con datos reales
                val headerView = binding.navigationView.getHeaderView(0)

                val txtNombre = headerView.findViewById<android.widget.TextView>(
                    R.id.txtNombreUsuario
                )
                val txtCorreo = headerView.findViewById<android.widget.TextView>(
                    R.id.txtCorreoUsuario
                )
                val txtRol = headerView.findViewById<android.widget.TextView>(
                    R.id.txtRolUsuario
                )
                val imgPerfil = headerView.findViewById<android.widget.ImageView>(
                    R.id.imgProfile
                )

                txtNombre?.text = "${usuario?.nombres} ${usuario?.apellidos}"
                txtCorreo?.text = usuario?.correo
                txtRol?.text = when (rol) {
                    "coordinador" -> "Coordinador"
                    "guia" -> "Guía"
                    else -> "Viajero"
                }

                if (!usuario?.foto_url.isNullOrEmpty()) {
                    imgPerfil?.load(usuario?.foto_url) {
                        transformations(CircleCropTransformation())
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun obtenerUsuarioCompleto(): Usuario? {
        val userId = SupabaseManager.client.auth
            .currentUserOrNull()?.id ?: return null

        val response = SupabaseManager.client
            .from("usuarios")
            .select { filter { eq("id", userId) } }
            .decodeList<Usuario>()

        return if (response.isNotEmpty()) response[0] else null
    }

    private fun logout() {
        lifecycleScope.launch {
            try {
                SupabaseManager.client.auth.signOut()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                startActivity(
                    Intent(this@MainActivity, LoginActivity::class.java)
                )
                finish()
            }
        }
    }
}