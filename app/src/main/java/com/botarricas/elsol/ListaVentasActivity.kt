// ListaVentasActivity.kt
package com.botarricas.elsol

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.botarricas.elsol.models.VentaCompleta
import com.botarricas.elsol.viewmodels.VentaViewModel
import com.botarricas.elsol.viewmodels.MainViewModelFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

class ListaVentasActivity : AppCompatActivity() {

    private lateinit var viewModel: VentaViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: VentasAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_ventas)

        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Ventas del Día"

        val factory = MainViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[VentaViewModel::class.java]

        recyclerView = findViewById(R.id.recyclerViewVentas)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = VentasAdapter(
            onEliminar = { venta ->
                confirmarEliminar(venta)
            }
        )
        recyclerView.adapter = adapter

        viewModel.ventasDelDia.observe(this) { ventas ->
            adapter.submitList(ventas)
            findViewById<TextView>(R.id.textCantidadVentas)?.text =
                "${ventas.size} ventas registradas"
        }
    }

    private fun confirmarEliminar(venta: VentaCompleta) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Venta")
            .setMessage("¿Eliminar venta de ${venta.tienda.nombre} por $${String.format("%.2f", venta.venta.total)}?")
            .setPositiveButton("Eliminar") { _, _ ->
                // Implementar eliminación
                Toast.makeText(this, "Venta eliminada", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}

class VentasAdapter(
    private val onEliminar: (VentaCompleta) -> Unit
) : RecyclerView.Adapter<VentasAdapter.VentaViewHolder>() {

    private var ventas = listOf<VentaCompleta>()

    fun submitList(nuevasVentas: List<VentaCompleta>) {
        ventas = nuevasVentas
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VentaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_venta, parent, false)
        return VentaViewHolder(view)
    }

    override fun onBindViewHolder(holder: VentaViewHolder, position: Int) {
        holder.bind(ventas[position])
    }

    override fun getItemCount() = ventas.size

    inner class VentaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textTienda: TextView = itemView.findViewById(R.id.textTiendaVenta)
        private val textTotal: TextView = itemView.findViewById(R.id.textTotalVenta)
        private val textFecha: TextView = itemView.findViewById(R.id.textFechaVenta)
        private val textProductos: TextView = itemView.findViewById(R.id.textProductosVenta)
        private val btnEliminar: MaterialButton = itemView.findViewById(R.id.btnEliminarVenta)

        fun bind(ventaCompleta: VentaCompleta) {
            textTienda.text = ventaCompleta.tienda.nombre
            textTotal.text = "$${String.format("%.2f", ventaCompleta.venta.total)}"
            textFecha.text = SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(Date(ventaCompleta.venta.fecha))

            val productos = ventaCompleta.detalles.joinToString(", ") { detalle ->
                "${detalle.detalle.cantidad}x ${detalle.producto.nombre}"
            }
            textProductos.text = productos

            btnEliminar.setOnClickListener {
                onEliminar(ventaCompleta)
            }
        }
    }
}