package com.example.destinoscol

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.lifecycle.lifecycleScope
import com.example.destinoscol.data.remote.SupabaseManager
import com.example.destinoscol.databinding.ActivityMainBinding
import com.example.destinoscol.ui.destinos.DestinosFragment
import com.example.destinoscol.ui.home.HomeFragment
import com.example.destinoscol.ui.perfil.PerfilFragment
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import com.example.destinoscol.data.model.Usuario

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        configurarDrawer()

        cargarFragmentoInicio()

        validarRol()
    }

    private fun configurarDrawer() {

        // MENU
        binding.btnMenu.setOnClickListener {

            binding.drawerLayout.openDrawer(
                GravityCompat.START
            )
        }

        // BOTTOM NAVIGATION
        binding.bottomNavigation.setOnItemSelectedListener {

            when (it.itemId) {

                R.id.nav_home -> {

                    supportFragmentManager.beginTransaction()
                        .replace(
                            R.id.contenedor,
                            HomeFragment()
                        )
                        .commit()

                    true
                }

                R.id.nav_destinos -> {

                    supportFragmentManager.beginTransaction()
                        .replace(
                            R.id.contenedor,
                            DestinosFragment()
                        )
                        .commit()

                    true
                }

                R.id.nav_profile -> {

                    supportFragmentManager.beginTransaction()
                        .replace(
                            R.id.contenedor,
                            PerfilFragment()
                        )
                        .commit()

                    true
                }

                else -> true
            }
        }

        // DRAWER
        binding.navigationView.setNavigationItemSelectedListener {

            when (it.itemId) {

                R.id.nav_inicio -> {

                    supportFragmentManager.beginTransaction()
                        .replace(
                            R.id.contenedor,
                            HomeFragment()
                        )
                        .commit()
                }

                R.id.nav_destinos -> {

                    supportFragmentManager.beginTransaction()
                        .replace(
                            R.id.contenedor,
                            DestinosFragment()
                        )
                        .commit()
                }

                R.id.nav_profile -> {

                    supportFragmentManager.beginTransaction()
                        .replace(
                            R.id.contenedor,
                            PerfilFragment()
                        )
                        .commit()
                }

                R.id.nav_logout -> {

                    logout()
                }
            }

            binding.drawerLayout.closeDrawer(
                GravityCompat.START
            )

            true
        }
    }

    private fun cargarFragmentoInicio() {

        supportFragmentManager.beginTransaction()
            .replace(
                R.id.contenedor,
                HomeFragment()
            )
            .commit()
    }

    private fun validarRol() {

        lifecycleScope.launch {

            val rol = obtenerRol()

            val menu =
                binding.navigationView.menu

            // VIAJERO
            if (rol == "viajero") {

                menu.findItem(R.id.nav_destinos)
                    .isVisible = false
            }

            // GUIA
            if (rol == "guia") {

                menu.findItem(R.id.nav_destinos)
                    .isVisible = true
            }

            // COORDINADOR
            if (rol == "coordinador") {

                menu.findItem(R.id.nav_destinos)
                    .isVisible = true
            }
        }
    }

    private suspend fun obtenerRol(): String {

        val userId =
            SupabaseManager.client.auth
                .currentUserOrNull()?.id

        val response =
            SupabaseManager.client
                .from("usuarios")
                .select {

                    filter {
                        eq("id", userId!!)
                    }
                }
                .decodeList<Usuario>()

        return if (response.isNotEmpty()) {
            response[0].rol
        } else {
            "viajero"
        }
    }

    private fun logout() {

        lifecycleScope.launch {

            SupabaseManager.client.auth.signOut()

            startActivity(
                Intent(
                    this@MainActivity,
                    com.example.destinoscol.ui.auth.LoginActivity::class.java
                )
            )

            finish()
        }
    }
}