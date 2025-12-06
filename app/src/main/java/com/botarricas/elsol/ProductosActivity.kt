// ProductosActivity.kt
package com.botarricas.elsol

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.botarricas.elsol.models.Producto
import com.botarricas.elsol.viewmodels.ProductoViewModel
import com.botarricas.elsol.viewmodels.MainViewModelFactory
import android.view.LayoutInflater
import android.view.ViewGroup

class ProductosActivity : AppCompatActivity() {

    private lateinit var viewModel: ProductoViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProductosAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout. activity_productos)

        // Configurar Toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Productos"

        // Inicializar ViewModel
        val factory = MainViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[ProductoViewModel::class.java]

        // Configurar RecyclerView
        recyclerView = findViewById(R.id.recyclerViewProductos)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ProductosAdapter()
        recyclerView.adapter = adapter

        // Observar productos
        viewModel.todosLosProductos.observe(this) { productos ->
            adapter.submitList(productos)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}

class ProductosAdapter : RecyclerView.Adapter<ProductosAdapter.ProductoViewHolder>() {

    private var productos = listOf<Producto>()

    fun submitList(nuevosProductos: List<Producto>) {
        productos = nuevosProductos
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)
        return ProductoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        holder.bind(productos[position])
    }

    override fun getItemCount() = productos.size

    inner class ProductoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textNombre: TextView = itemView.findViewById(R.id.textProductoNombre)
        private val textPrecio: TextView = itemView.findViewById(R.id.textProductoPrecio)
        private val textCategoria: TextView = itemView.findViewById(R.id.textCategoria)

        fun bind(producto: Producto) {
            textNombre.text = producto.nombre
            textPrecio.text = "$${String.format("%.2f", producto.precioVenta)}"
            textCategoria.text = producto.categoria
        }
    }
}