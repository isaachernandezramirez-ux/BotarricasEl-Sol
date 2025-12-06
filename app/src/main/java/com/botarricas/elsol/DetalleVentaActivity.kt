// DetalleVentaActivity.kt
package com.botarricas.elsol

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import android.widget.TextView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.botarricas.elsol.models.Producto
import com.botarricas.elsol.models.Tienda
import com.botarricas.elsol.viewmodels.VentaViewModel
import com.botarricas.elsol.viewmodels.ProductoViewModel
import com.botarricas.elsol.viewmodels.MainViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.botarricas.elsol.data.AppDatabase
import com.botarricas.elsol.repository.BotarricasRepository

class DetalleVentaActivity : AppCompatActivity() {

    private lateinit var ventaViewModel: VentaViewModel
    private lateinit var productoViewModel: ProductoViewModel
    private lateinit var repository: BotarricasRepository

    private lateinit var recyclerViewProductos: RecyclerView
    private lateinit var textTotal: TextView
    private lateinit var textNombreTienda: TextView
    private lateinit var textDireccionTienda: TextView
    private lateinit var btnGuardarVenta: MaterialButton

    private var tiendaId: Long = 0
    private lateinit var productosAdapter: ProductosVentaDirectaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_venta)

        // Obtener ID de tienda
        tiendaId = intent.getLongExtra("TIENDA_ID", 0)

        if (tiendaId == 0L) {
            Toast.makeText(this, "Error: Tienda no encontrada", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Inicializar ViewModels y Repository
        val factory = MainViewModelFactory(application)
        ventaViewModel = ViewModelProvider(this, factory)[VentaViewModel::class.java]
        productoViewModel = ViewModelProvider(this, factory)[ProductoViewModel::class.java]
        repository = BotarricasRepository(AppDatabase.getDatabase(application))

        // Configurar Toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Registrar Venta"

        // Inicializar vistas
        textNombreTienda = findViewById(R.id.textNombreTienda)
        textDireccionTienda = findViewById(R.id.textDireccionTienda)
        textTotal = findViewById(R.id.textTotal)
        btnGuardarVenta = findViewById(R.id.btnGuardarVenta)

        // Cargar información de la tienda
        cargarTienda()
        // Configurar RecyclerView de Productos
        recyclerViewProductos = findViewById(R.id.recyclerViewProductos)
        recyclerViewProductos.layoutManager = LinearLayoutManager(this)
        productosAdapter = ProductosVentaDirectaAdapter(
            onCantidadChanged = { producto, cantidad ->
                // Esta función ya no se usa con clicks rápidos
            }
        )
        recyclerViewProductos.adapter = productosAdapter

        // Observar productos disponibles
        productoViewModel.todosLosProductos.observe(this) { productos ->
            productosAdapter.submitList(productos)
        }

        // Observar total
        ventaViewModel.totalVenta.observe(this) { total ->
            textTotal.text = "Total: $${String.format("%.2f", total)}"
        }

        // Botón CALCULAR TOTAL (nuevo)
        val btnCalcularTotal = findViewById<MaterialButton>(R.id.btnCalcularTotal)
        btnCalcularTotal.setOnClickListener {
            calcularTotal()
        }

        // Botón guardar venta
        btnGuardarVenta.setOnClickListener {
            guardarVenta()
        }
    }
        private fun calcularTotal() {
            // Limpiar carrito primero
            ventaViewModel.limpiarCarrito()

            // Obtener todas las cantidades del adapter
            val cantidades = productosAdapter.getCantidades()

            // Agregar cada producto al carrito
            productoViewModel.todosLosProductos.observe(this) { productos ->
                productos.forEach { producto ->
                    val cantidad = cantidades[producto.id] ?: 0
                    if (cantidad > 0) {
                        ventaViewModel.agregarProductoACarrito(producto, cantidad)
                    }
                }
            }

            Toast.makeText(this, "Total calculado", Toast.LENGTH_SHORT).show()
        }

        private fun cargarTienda() {
            CoroutineScope(Dispatchers.IO).launch {
                val tienda = repository.getTiendaById(tiendaId)
                withContext(Dispatchers.Main) {
                    tienda?.let {
                        textNombreTienda.text = it.nombre
                        textDireccionTienda.text = it.direccion
                    }
                }
            }
        }

        private fun guardarVenta() {
            // Primero calcular el total
            calcularTotal()

            // Esperar un momento para que se procese
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                val observaciones = findViewById<TextInputEditText>(R.id.editTextObservaciones)
                    ?.text.toString()

                ventaViewModel.guardarVenta(tiendaId, observaciones) {
                    Toast.makeText(this, "Venta guardada exitosamente", Toast.LENGTH_SHORT).show()
                    productosAdapter.limpiarCantidades()
                    finish()
                }
            }, 300)
        }

        override fun onSupportNavigateUp(): Boolean {
            onBackPressed()
            return true
        }
    }

    // Adapter para productos con +/- directamente
// Adapter para productos con +/- directamente - CORREGIDO
// Adapter para productos con +/- directamente - CORREGIDO v2
    class ProductosVentaDirectaAdapter(
        private val onCantidadChanged: (Producto, Int) -> Unit
    ) : RecyclerView.Adapter<ProductosVentaDirectaAdapter.ProductoViewHolder>() {

        private var productos = listOf<Producto>()
        private val cantidades = mutableMapOf<Long, Int>()

        fun submitList(nuevosProductos: List<Producto>) {
            productos = nuevosProductos
            notifyDataSetChanged()
        }

        fun getCantidades(): Map<Long, Int> = cantidades.toMap()

        fun limpiarCantidades() {
            cantidades.clear()
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_producto_venta_directa, parent, false)
            return ProductoViewHolder(view)
        }

        override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
            holder.bind(productos[position])
        }

        override fun getItemCount() = productos.size

        inner class ProductoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val textNombre: TextView = itemView.findViewById(R.id.textProductoNombre)
            private val textPrecio: TextView = itemView.findViewById(R.id.textProductoPrecio)
            private val textCantidad: TextView = itemView.findViewById(R.id.textCantidad)
            private val btnSumar: MaterialButton = itemView.findViewById(R.id.btnSumar)
            private val btnRestar: MaterialButton = itemView.findViewById(R.id.btnRestar)

            fun bind(producto: Producto) {
                textNombre.text = producto.nombre
                textPrecio.text = "$${String.format("%.2f", producto.precioVenta)}"

                actualizarVista(producto)

                btnSumar.setOnClickListener {
                    // CORRECCIÓN: Obtener la cantidad directamente del Map
                    val cantidadActual = cantidades[producto.id] ?: 0
                    val nuevaCantidad = cantidadActual + 1
                    cantidades[producto.id] = nuevaCantidad

                    actualizarVista(producto)
                }

                btnRestar.setOnClickListener {
                    val cantidadActual = cantidades[producto.id] ?: 0
                    if (cantidadActual > 0) {
                        val nuevaCantidad = cantidadActual - 1
                        if (nuevaCantidad == 0) {
                            cantidades.remove(producto.id)
                        } else {
                            cantidades[producto.id] = nuevaCantidad
                        }

                        actualizarVista(producto)
                    }
                }
            }

            private fun actualizarVista(producto: Producto) {
                val cantidadActual = cantidades[producto.id] ?: 0
                textCantidad.text = cantidadActual.toString()

                // Cambiar color si hay cantidad
                if (cantidadActual > 0) {
                    itemView.setBackgroundColor(itemView.context.getColor(android.R.color.holo_green_light))
                } else {
                    itemView.setBackgroundColor(itemView.context.getColor(android.R.color.white))
                }
            }
        }
    }
