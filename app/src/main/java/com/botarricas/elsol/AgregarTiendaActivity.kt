// AgregarTiendaActivity.kt
package com.botarricas.elsol

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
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
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.botarricas.elsol.models.Tienda
import com.botarricas.elsol.viewmodels.TiendaViewModel
import com.botarricas.elsol.viewmodels.MainViewModelFactory
import java.util.Locale

class AgregarTiendaActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var tiendaViewModel: TiendaViewModel
    private lateinit var googleMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private lateinit var editTextNombre: TextInputEditText
    private lateinit var editTextDireccion: TextInputEditText
    private lateinit var editTextTelefono: TextInputEditText
    private lateinit var editTextNotas: TextInputEditText
    private lateinit var editTextHora: TextInputEditText
    private lateinit var spinnerDia: Spinner
    private lateinit var spinnerRuta: Spinner
    private lateinit var btnGuardar: MaterialButton
    private lateinit var btnUbicarMapa: MaterialButton

    private var latitudSeleccionada: Double = 0.0
    private var longitudSeleccionada: Double = 0.0
    private var ubicacionSeleccionada = false

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_tienda)

        // Configurar Toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Agregar Tienda"

        // Inicializar ViewModel
        val factory = MainViewModelFactory(application)
        tiendaViewModel = ViewModelProvider(this, factory)[TiendaViewModel::class.java]

        // Inicializar cliente de ubicación
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Inicializar vistas
        editTextNombre = findViewById(R.id.editTextNombre)
        editTextDireccion = findViewById(R.id.editTextDireccion)
        editTextTelefono = findViewById(R.id.editTextTelefono)
        editTextNotas = findViewById(R.id.editTextNotas)
        editTextHora = findViewById(R.id.editTextHora)
        spinnerDia = findViewById(R.id.spinnerDia)
        spinnerRuta = findViewById(R.id.spinnerRuta)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnUbicarMapa = findViewById(R.id.btnUbicarMapa)

        // Configurar Spinners
        configurarSpinners()

        // Configurar Mapa
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // Botón ubicar en mapa
        btnUbicarMapa.setOnClickListener {
            obtenerUbicacionActual()
        }

        // Botón guardar
        btnGuardar.setOnClickListener {
            guardarTienda()
        }
    }

    private fun configurarSpinners() {
        // Spinner de días
        val dias = arrayOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
        val adapterDias = ArrayAdapter(this, android.R.layout.simple_spinner_item, dias)
        adapterDias.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerDia.adapter = adapterDias

        // Spinner de rutas (1-10) con nombres
        val rutas = arrayOf(
            "Ruta 1 - Lunes 1: VillaFrontera",
            "Ruta 2 - Martes 1: Nopalucan-Grajales",
            "Ruta 3 - Miércoles 1: Sin nombre",
            "Ruta 4 - Jueves 1: Amozoc-Carpinteros-TepeacaSur",
            "Ruta 5 - Viernes 1: Sin nombre",
            "Ruta 6 - Lunes 2: Valsequillo",
            "Ruta 7 - Martes 2: Xoxtla-Zacatelco",
            "Ruta 8 - Miércoles 2: TepeacaNorte-Cuapiaxtla",
            "Ruta 9 - Jueves 2: SantaAna-Tlaxcala",
            "Ruta 10 - Viernes 2: Panzacola"
        )
        val adapterRutas = ArrayAdapter(this, android.R.layout.simple_spinner_item, rutas)
        adapterRutas.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerRuta.adapter = adapterRutas
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        // Configurar mapa
        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.uiSettings.isMyLocationButtonEnabled = true

        // Solicitar permisos de ubicación
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            googleMap.isMyLocationEnabled = true
            obtenerUbicacionActual()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        }

        // Clic en el mapa para seleccionar ubicación
        googleMap.setOnMapClickListener { latLng ->
            seleccionarUbicacion(latLng)
        }
    }

    private fun obtenerUbicacionActual() {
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
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
                seleccionarUbicacion(currentLatLng)
            }
        }
    }

    private fun seleccionarUbicacion(latLng: LatLng) {
        googleMap.clear()
        googleMap.addMarker(
            MarkerOptions()
                .position(latLng)
                .title("Ubicación de la tienda")
        )

        latitudSeleccionada = latLng.latitude
        longitudSeleccionada = latLng.longitude
        ubicacionSeleccionada = true

        // Obtener dirección (Geocoding inverso)
        try {
            val geocoder = Geocoder(this, Locale.getDefault())
            val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)

            if (addresses != null && addresses.isNotEmpty()) {
                val address = addresses[0]
                val direccion = address.getAddressLine(0)
                editTextDireccion.setText(direccion)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun guardarTienda() {
        val nombre = editTextNombre.text.toString().trim()
        val direccion = editTextDireccion.text.toString().trim()
        val telefono = editTextTelefono.text.toString().trim()
        val notas = editTextNotas.text.toString().trim()
        val hora = editTextHora.text.toString().trim()
        val diaSeleccionado = spinnerDia.selectedItemPosition + 1 // 1-7
        val rutaSeleccionada = spinnerRuta.selectedItemPosition + 1 // 1-15

        // Validaciones
        if (nombre.isEmpty()) {
            editTextNombre.error = "El nombre es requerido"
            return
        }

        if (direccion.isEmpty()) {
            editTextDireccion.error = "La dirección es requerida"
            return
        }

        if (!ubicacionSeleccionada) {
            Toast.makeText(this, "Por favor selecciona una ubicación en el mapa", Toast.LENGTH_LONG).show()
            return
        }

        // Crear tienda
        val tienda = Tienda(
            nombre = nombre,
            direccion = direccion,
            latitud = latitudSeleccionada,
            longitud = longitudSeleccionada,
            telefono = telefono,
            diaVisita = diaSeleccionado,
            rutaNumero = rutaSeleccionada,
            horaPreferida = hora,
            notas = notas
        )

        // Guardar en base de datos
        tiendaViewModel.insertTienda(tienda)

        Toast.makeText(this, "Tienda guardada exitosamente", Toast.LENGTH_SHORT).show()
        finish()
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
                    obtenerUbicacionActual()
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
