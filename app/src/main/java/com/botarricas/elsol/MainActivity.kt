// MainActivity.kt
package com.botarricas.elsol

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.LocationServices
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.card.MaterialCardView
import android.widget.TextView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.botarricas.elsol.models.Tienda
import com.botarricas.elsol.viewmodels.MainViewModel
import com.botarricas.elsol.viewmodels.MainViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TiendaAdapter

    // NUEVAS VARIABLES para tracking de ruta
    private var rutaIniciada = false
    private var tiempoInicioRuta: Long = 0
    private lateinit var btnIniciarRuta: MaterialButton
    private lateinit var btnTerminarRuta: MaterialButton
    private lateinit var btnGenerarReporte: MaterialButton
    private lateinit var btnEnviarWhatsApp: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Configurar Toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.title = "Botarricas el Sol"

        // Inicializar ViewModel
        val factory = MainViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]

        // Configurar RecyclerView
        recyclerView = findViewById(R.id.recyclerViewTiendas)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = TiendaAdapter { tienda ->
            // Clic en tienda
            val intent = Intent(this, DetalleVentaActivity::class.java)
            intent.putExtra("TIENDA_ID", tienda.id)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        // Observar tiendas del día
        viewModel.tiendasDelDia.observe(this) { tiendas ->
            adapter.submitList(tiendas)
            findViewById<TextView>(R.id.textEmptyState)?.visibility =
                if (tiendas.isEmpty()) View.VISIBLE else View.GONE
        }

        // Observar reporte del día
        viewModel.reporteDelDia.observe(this) { reportes ->
            reportes.firstOrNull()?.let { reporte ->
                findViewById<TextView>(R.id.textVentasTotales)?.text =
                    "Ventas: ${reporte.totalVentas}"
                findViewById<TextView>(R.id.textMontoTotal)?.text =
                    "Total: $${String.format("%.2f", reporte.montoTotal)}"
                findViewById<TextView>(R.id.textTiendasVisitadas)?.text =
                    "Tiendas: ${reporte.tiendasVisitadas}"
            }
        }

        // FAB para agregar tienda
        findViewById<FloatingActionButton>(R.id.fabAgregarTienda).setOnClickListener {
            val intent = Intent(this, AgregarTiendaActivity::class.java)
            startActivity(intent)
        }

        // Botones de navegación
        findViewById<MaterialCardView>(R.id.cardRutas).setOnClickListener {
            startActivity(Intent(this, RutasActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cardMapa).setOnClickListener {
            startActivity(Intent(this, MapaRutaActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cardReporte).setOnClickListener {
            startActivity(Intent(this, ReporteActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cardProductos).setOnClickListener {
            startActivity(Intent(this, ProductosActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.cardGastos).setOnClickListener {
            startActivity(Intent(this, GastosActivity::class.java))
        }


        // Nuevos botones para control de ruta y reportes
        btnIniciarRuta = findViewById(R.id.btnIniciarRuta)
        btnTerminarRuta = findViewById(R.id.btnTerminarRuta)
        btnGenerarReporte = findViewById(R.id.btnGenerarReporte)
        btnEnviarWhatsApp = findViewById(R.id.btnEnviarWhatsApp)

        // Inicialmente solo el botón de iniciar ruta está visible
        btnTerminarRuta.visibility = View.GONE

        // Botón Iniciar Ruta
        btnIniciarRuta.setOnClickListener {
            iniciarRuta()
        }

        // Botón Terminar Ruta
        btnTerminarRuta.setOnClickListener {
            terminarRuta()
        }

        // Botón Generar Reporte
        btnGenerarReporte.setOnClickListener {
            generarReporte()
        }

        // Botón Enviar WhatsApp
        btnEnviarWhatsApp.setOnClickListener {
            enviarReportePorWhatsApp()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_buscar -> {
                // Implementar búsqueda
                true
            }
            R.id.action_configuracion -> {
                // Implementar configuración
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // ==================== FUNCIONES DE RUTA Y REPORTES ====================

    private fun iniciarRuta() {
        rutaIniciada = true
        tiempoInicioRuta = System.currentTimeMillis()

        btnIniciarRuta.visibility = View.GONE
        btnTerminarRuta.visibility = View.VISIBLE

        // Cambiar color del botón terminar a rojo
        btnTerminarRuta.setBackgroundColor(getColor(android.R.color.holo_red_dark))

        Toast.makeText(this, "Ruta iniciada - Compartiendo ubicación", Toast.LENGTH_SHORT).show()

        // Compartir ubicación en tiempo real
        compartirUbicacionTiempoReal()
    }

    private fun terminarRuta() {
        rutaIniciada = false

        btnIniciarRuta.visibility = View.VISIBLE
        btnTerminarRuta.visibility = View.GONE

        val duracion = (System.currentTimeMillis() - tiempoInicioRuta) / 1000 / 60 // minutos

        Toast.makeText(this, "Ruta terminada - Duración: $duracion min", Toast.LENGTH_LONG).show()

        // Generar y enviar reporte automáticamente
        generarYEnviarReporte()
    }

    private fun compartirUbicacionTiempoReal() {
        // Obtener ubicación actual
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    // Crear enlace de Google Maps con ubicación en tiempo real
                    val mensaje = """
                    🚚 *Ruta Iniciada - Botarricas El Sol*
                    
                    📍 Ubicación en tiempo real:
                    https://www.google.com/maps?q=${it.latitude},${it.longitude}
                    
                    ⏰ Hora de inicio: ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())}
                    
                    _Recibirás el reporte al finalizar la ruta_
                """.trimIndent()

                    enviarWhatsApp(mensaje)
                }
            }
        } else {
            Toast.makeText(this, "Necesitas activar permisos de ubicación", Toast.LENGTH_SHORT).show()
        }
    }

    private fun generarReporte(): String {
        val reporteTexto = StringBuilder()

        reporteTexto.append("📊 *REPORTE DE VENTAS*\n")
        reporteTexto.append("🗓️ Fecha: ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())}\n")
        reporteTexto.append("━━━━━━━━━━━━━━━━━\n\n")

        // Obtener datos del reporte
        viewModel.reporteDelDia.observe(this) { reportes ->
            reportes.firstOrNull()?.let { reporte ->
                reporteTexto.append("💰 *RESUMEN*\n")
                reporteTexto.append("• Total de Ventas: ${reporte.totalVentas}\n")
                reporteTexto.append("• Monto Total: $${String.format("%.2f", reporte.montoTotal)}\n")
                reporteTexto.append("• Tiendas Visitadas: ${reporte.tiendasVisitadas}\n\n")
            }
        }

        // Productos vendidos COMPLETO
        reporteTexto.append("📦 *PRODUCTOS VENDIDOS*\n")
        reporteTexto.append("━━━━━━━━━━━━━━━━━\n")

        viewModel.productosMasVendidos.observe(this) { productos ->
            if (productos.isEmpty()) {
                reporteTexto.append("Sin ventas registradas hoy\n\n")
            } else {
                productos.forEachIndexed { index, producto ->
                    reporteTexto.append("${index + 1}. ${producto.productoNombre}\n")
                    reporteTexto.append("   📊 Cantidad: ${producto.cantidadTotal} unidades\n")
                    reporteTexto.append("   💵 Total: $${String.format("%.2f", producto.montoTotal)}\n")
                    reporteTexto.append("\n")
                }
            }
        }

        reporteTexto.append("━━━━━━━━━━━━━━━━━\n")
        reporteTexto.append("✅ Reporte generado por Botarricas El Sol")

        // Mostrar el reporte en un diálogo
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Reporte del Día")
            .setMessage(reporteTexto.toString())
            .setPositiveButton("Enviar por WhatsApp") { _, _ ->
                enviarWhatsApp(reporteTexto.toString())
            }
            .setNegativeButton("Cerrar", null)
            .show()

        return reporteTexto.toString()
    }

    private fun generarYEnviarReporte() {
        val reporte = generarReporte()

        // Esperar 1 segundo para que se genere el reporte
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            enviarReportePorWhatsApp()
        }, 1000)
    }

    private fun enviarReportePorWhatsApp() {
        generarReporte()
        // Ya se envía automáticamente desde el diálogo
    }

    private fun enviarWhatsApp(mensaje: String) {
        try {
            // IMPORTANTE: Cambia este número por el tuyo (con código de país, sin +)
            val numeroWhatsApp = "522215890670" // 52 (México) + tu número de 10 dígitos

            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse("https://wa.me/$numeroWhatsApp?text=${Uri.encode(mensaje)}")
            startActivity(intent)
        } catch (e: Exception) {
            // Si falla, abrir WhatsApp sin número específico
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "text/plain"
            intent.setPackage("com.whatsapp")
            intent.putExtra(Intent.EXTRA_TEXT, mensaje)

            try {
                startActivity(intent)
            } catch (ex: Exception) {
                Toast.makeText(this, "WhatsApp no está instalado", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

// ==================== ADAPTER ====================

// Adapter para el RecyclerView
class TiendaAdapter(
    private val onTiendaClick: (Tienda) -> Unit
) : RecyclerView.Adapter<TiendaAdapter.TiendaViewHolder>() {

    private var tiendas = listOf<Tienda>()

    fun submitList(nuevasTiendas: List<Tienda>) {
        tiendas = nuevasTiendas
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TiendaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tienda, parent, false)
        return TiendaViewHolder(view)
    }

    override fun onBindViewHolder(holder: TiendaViewHolder, position: Int) {
        holder.bind(tiendas[position])
    }

    override fun getItemCount() = tiendas.size

    inner class TiendaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textNombre: TextView = itemView.findViewById(R.id.textNombreTienda)
        private val textDireccion: TextView = itemView.findViewById(R.id.textDireccion)
        private val textRuta: TextView = itemView.findViewById(R.id.textRuta)
        private val textHora: TextView = itemView.findViewById(R.id.textHora)

        fun bind(tienda: Tienda) {
            textNombre.text = tienda.nombre
            textDireccion.text = tienda.direccion
            textRuta.text = "Ruta ${tienda.rutaNumero}"
            textHora.text = if (tienda.horaPreferida.isNotEmpty())
                tienda.horaPreferida else "Sin hora asignada"

            itemView.setOnClickListener { onTiendaClick(tienda) }
        }
    }
}