// ReporteActivity.kt
package com.botarricas.elsol

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.botarricas.elsol.models.ProductoVendido
import com.botarricas.elsol.viewmodels.MainViewModel
import com.botarricas.elsol.viewmodels.MainViewModelFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

class ReporteActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel
    private lateinit var textVentasTotales: TextView
    private lateinit var textMontoTotal: TextView
    private lateinit var textTiendasVisitadas: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProductosVendidosAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reporte)

        // Configurar Toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Reporte del Día"

        // Inicializar ViewModel
        val factory = MainViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]

        // Inicializar vistas
        textVentasTotales = findViewById(R.id.textVentasTotales)
        textMontoTotal = findViewById(R.id.textMontoTotal)
        textTiendasVisitadas = findViewById(R.id.textTiendasVisitadas)

        // Configurar RecyclerView para productos más vendidos
        recyclerView = findViewById(R.id.recyclerViewProductosVendidos)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ProductosVendidosAdapter()
        recyclerView.adapter = adapter

        // Observar reporte del día
        viewModel.reporteDelDia.observe(this) { reportes ->
            reportes.firstOrNull()?.let { reporte ->
                textVentasTotales.text = "Total de Ventas: ${reporte.totalVentas}"
                textMontoTotal.text = "Monto Total: $${String.format("%.2f", reporte.montoTotal)}"
                textTiendasVisitadas.text = "Tiendas Visitadas: ${reporte.tiendasVisitadas}"
            }
        }

        // Observar productos más vendidos
        viewModel.productosMasVendidos.observe(this) { productos ->
            adapter.submitList(productos)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}

class ProductosVendidosAdapter : RecyclerView.Adapter<ProductosVendidosAdapter.ProductoViewHolder>() {

    private var productos = listOf<ProductoVendido>()

    fun submitList(nuevosProductos: List<ProductoVendido>) {
        productos = nuevosProductos
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto_vendido, parent, false)
        return ProductoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        holder.bind(productos[position], position + 1)
    }

    override fun getItemCount() = productos.size

    inner class ProductoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textPosicion: TextView = itemView.findViewById(R.id.textPosicion)
        private val textNombre: TextView = itemView.findViewById(R.id.textProductoNombre)
        private val textCantidad: TextView = itemView.findViewById(R.id.textCantidad)
        private val textMonto: TextView = itemView.findViewById(R.id.textMonto)

        fun bind(producto: ProductoVendido, posicion: Int) {
            textPosicion.text = "$posicion."
            textNombre.text = producto.productoNombre
            textCantidad.text = "Cantidad: ${producto.cantidadTotal}"
            textMonto.text = "$${String.format("%.2f", producto.montoTotal)}"
        }
    }
}