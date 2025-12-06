// MapaRutaActivity.kt
package com.botarricas.elsol

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.android.material.button.MaterialButton
import com.botarricas.elsol.models.Tienda
import com.botarricas.elsol.viewmodels.MainViewModel
import com.botarricas.elsol.viewmodels.MainViewModelFactory

class MapaRutaActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var viewModel: MainViewModel
    private lateinit var googleMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var spinnerRuta: Spinner
    private lateinit var btnIniciarNavegacion: MaterialButton

    private var tiendasActuales = listOf<Tienda>()
    private var rutaSeleccionada = 1

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mapa_ruta)

        // Configurar Toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Mapa de Ruta"

        // Inicializar ViewModel
        val factory = MainViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]

        // Inicializar ubicación
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Inicializar vistas
        spinnerRuta = findViewById(R.id.spinnerRuta)
        btnIniciarNavegacion = findViewById(R.id.btnIniciarNavegacion)

        // Configurar Spinner de rutas
        configurarSpinnerRutas()

        // Configurar Mapa
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // Botón iniciar navegación
        btnIniciarNavegacion.setOnClickListener {
            iniciarNavegacion()
        }
    }

    private fun configurarSpinnerRutas() {
        val rutas = (1..15).map { "Ruta $it" }.toTypedArray()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, rutas)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerRuta.adapter = adapter

        spinnerRuta.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                rutaSeleccionada = position + 1
                cargarTiendasDeRuta()
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        // Configurar mapa
        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.uiSettings.isMyLocationButtonEnabled = true
        googleMap.uiSettings.isCompassEnabled = true

        // Solicitar permisos de ubicación
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            googleMap.isMyLocationEnabled = true
            centrarEnUbicacionActual()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        }

        // Cargar tiendas
        cargarTiendasDeRuta()
    }

    private fun centrarEnUbicacionActual() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            location?.let {
                val currentLatLng = LatLng(it.latitude, it.longitude)
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 13f))
            }
        }
    }

    private fun cargarTiendasDeRuta() {
        viewModel.getTiendasPorRuta(rutaSeleccionada).observe(this) { tiendas ->
            tiendasActuales = tiendas
            mostrarTiendasEnMapa(tiendas)
        }
    }

    private fun mostrarTiendasEnMapa(tiendas: List<Tienda>) {
        googleMap.clear()

        if (tiendas.isEmpty()) {
            Toast.makeText(this, "No hay tiendas en esta ruta", Toast.LENGTH_SHORT).show()
            return
        }

        val boundsBuilder = LatLngBounds.Builder()
        val waypoints = mutableListOf<LatLng>()

        // Agregar marcadores
        tiendas.forEachIndexed { index, tienda ->
            val position = LatLng(tienda.latitud, tienda.longitud)
            waypoints.add(position)
            boundsBuilder.include(position)

            // Color según el orden
            val markerColor = when {
                index == 0 -> BitmapDescriptorFactory.HUE_GREEN // Primera tienda
                index == tiendas.size - 1 -> BitmapDescriptorFactory.HUE_RED // Última tienda
                else -> BitmapDescriptorFactory.HUE_AZURE // Tiendas intermedias
            }

            googleMap.addMarker(
                MarkerOptions()
                    .position(position)
                    .title("${index + 1}. ${tienda.nombre}")
                    .snippet(tienda.direccion)
                    .icon(BitmapDescriptorFactory.defaultMarker(markerColor))
            )
        }

        // Dibujar líneas entre tiendas (ruta simple)
        if (waypoints.size > 1) {
            val polylineOptions = PolylineOptions()
                .addAll(waypoints)
                .color(Color.BLUE)
                .width(10f)
                .geodesic(true)

            googleMap.addPolyline(polylineOptions)
        }

        // Ajustar cámara para mostrar todas las tiendas
        try {
            val bounds = boundsBuilder.build()
            val padding = 100 // padding en pixels
            googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Mostrar info al hacer clic en marcador
        googleMap.setOnMarkerClickListener { marker ->
            marker.showInfoWindow()
            true
        }

        // Abrir detalle de tienda al hacer clic en info window
        googleMap.setOnInfoWindowClickListener { marker ->
            val tienda = tiendas.find {
                it.latitud == marker.position.latitude &&
                        it.longitud == marker.position.longitude
            }

            tienda?.let {
                val intent = Intent(this, DetalleVentaActivity::class.java)
                intent.putExtra("TIENDA_ID", it.id)
                startActivity(intent)
            }
        }
    }

    private fun iniciarNavegacion() {
        if (tiendasActuales.isEmpty()) {
            Toast.makeText(this, "No hay tiendas en esta ruta", Toast.LENGTH_SHORT).show()
            return
        }

        // Crear waypoints para Google Maps
        val waypoints = tiendasActuales.joinToString("|") { tienda ->
            "${tienda.latitud},${tienda.longitud}"
        }

        // Obtener ubicación actual
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                val origen = if (location != null) {
                    "${location.latitude},${location.longitude}"
                } else {
                    val primeraTienda = tiendasActuales.first()
                    "${primeraTienda.latitud},${primeraTienda.longitud}"
                }

                val destino = tiendasActuales.last().let {
                    "${it.latitud},${it.longitud}"
                }

                // Crear intent para Google Maps con waypoints
                val gmmIntentUri = Uri.parse(
                    "https://www.google.com/maps/dir/?api=1" +
                            "&origin=$origen" +
                            "&destination=$destino" +
                            "&waypoints=$waypoints" +
                            "&travelmode=driving"
                )

                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                mapIntent.setPackage("com.google.android.apps.maps")

                if (mapIntent.resolveActivity(packageManager) != null) {
                    startActivity(mapIntent)
                } else {
                    Toast.makeText(
                        this,
                        "Google Maps no está instalado",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    googleMap.isMyLocationEnabled = true
                    centrarEnUbicacionActual()
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}