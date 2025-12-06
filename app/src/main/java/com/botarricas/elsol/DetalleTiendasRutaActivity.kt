// DetalleTiendasRutaActivity.kt
package com.botarricas.elsol

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.botarricas.elsol.models.Tienda
import com.botarricas.elsol.viewmodels.TiendaViewModel
import com.botarricas.elsol.viewmodels.MainViewModelFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import android.widget.PopupMenu

class DetalleTiendasRutaActivity : AppCompatActivity() {

    private lateinit var viewModel: TiendaViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TiendasRutaAdapter
    private var rutaNumero: Int = 0

    private val nombresRutas = mapOf(
        1 to "Lunes 1: VillaFrontera",
        2 to "Martes 1: Nopalucan-Grajales",
        3 to "Miércoles 1: Sin nombre",
        4 to "Jueves 1: Amozoc-Carpinteros-TepeacaSur",
        5 to "Viernes 1: Sin nombre",
        6 to "Lunes 2: Valsequillo",
        7 to "Martes 2: Xoxtla-Zacatelco",
        8 to "Miércoles 2: TepeacaNorte-Cuapiaxtla",
        9 to "Jueves 2: SantaAna-Tlaxcala",
        10 to "Viernes 2: Panzacola"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_tiendas_ruta)

        rutaNumero = intent.getIntExtra("RUTA_NUMERO", 0)

        if (rutaNumero == 0) {
            Toast.makeText(this, "Error: Ruta no encontrada", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Configurar Toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = nombresRutas[rutaNumero] ?: "Ruta $rutaNumero"

        // Inicializar ViewModel
        val factory = MainViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[TiendaViewModel::class.java]

        // Configurar RecyclerView
        recyclerView = findViewById(R.id.recyclerViewTiendasRuta)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = TiendasRutaAdapter(
            onVender = { tienda ->
                abrirVenta(tienda)
            },
            onEditar = { tienda ->
                editarTienda(tienda)
            },
            onEliminar = { tienda ->
                confirmarEliminar(tienda)
            },
            onMostrarMapa = { tienda ->
                mostrarEnMapa(tienda)
            }
        )
        recyclerView.adapter = adapter

        // Observar tiendas de la ruta
        viewModel.getTiendasPorRuta(rutaNumero).observe(this) { tiendas ->
            adapter.submitList(tiendas)
            findViewById<TextView>(R.id.textCantidadTiendas)?.text =
                "${tiendas.size} tiendas en esta ruta"
        }

        // FAB para agregar tienda
        findViewById<FloatingActionButton>(R.id.fabAgregarTienda).setOnClickListener {
            val intent = Intent(this, AgregarTiendaActivity::class.java)
            intent.putExtra("RUTA_NUMERO", rutaNumero)
            startActivity(intent)
        }
    }

    private fun abrirVenta(tienda: Tienda) {
        val intent = Intent(this, DetalleVentaActivity::class.java)
        intent.putExtra("TIENDA_ID", tienda.id)
        startActivity(intent)
    }

    private fun editarTienda(tienda: Tienda) {
        val intent = Intent(this, EditarTiendaActivity::class.java)
        intent.putExtra("TIENDA_ID", tienda.id)
        startActivity(intent)
    }

    private fun confirmarEliminar(tienda: Tienda) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Tienda")
            .setMessage("¿Eliminar ${tienda.nombre}?\n\nEsto también eliminará todas las ventas asociadas.")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.deleteTienda(tienda)
                Toast.makeText(this, "Tienda eliminada", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarEnMapa(tienda: Tienda) {
        val intent = Intent(android.content.Intent.ACTION_VIEW)
        intent.data = android.net.Uri.parse("geo:${tienda.latitud},${tienda.longitud}?q=${tienda.latitud},${tienda.longitud}(${tienda.nombre})")
        startActivity(intent)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}

// Adapter para tiendas de una ruta
class TiendasRutaAdapter(
    private val onVender: (Tienda) -> Unit,
    private val onEditar: (Tienda) -> Unit,
    private val onEliminar: (Tienda) -> Unit,
    private val onMostrarMapa: (Tienda) -> Unit
) : RecyclerView.Adapter<TiendasRutaAdapter.TiendaViewHolder>() {

    private var tiendas = listOf<Tienda>()

    fun submitList(nuevasTiendas: List<Tienda>) {
        tiendas = nuevasTiendas
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TiendaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tienda_detalle, parent, false)
        return TiendaViewHolder(view)
    }

    override fun onBindViewHolder(holder: TiendaViewHolder, position: Int) {
        holder.bind(tiendas[position], position + 1)
    }

    override fun getItemCount() = tiendas.size

    inner class TiendaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textNumero: TextView = itemView.findViewById(R.id.textNumeroOrden)
        private val textNombre: TextView = itemView.findViewById(R.id.textNombreTienda)
        private val textDireccion: TextView = itemView.findViewById(R.id.textDireccion)
        private val textHora: TextView = itemView.findViewById(R.id.textHora)
        private val btnVender: MaterialButton = itemView.findViewById(R.id.btnVender)
        private val btnOpciones: MaterialButton = itemView.findViewById(R.id.btnOpciones)

        fun bind(tienda: Tienda, numero: Int) {
            textNumero.text = "$numero"
            textNombre.text = tienda.nombre
            textDireccion.text = tienda.direccion
            textHora.text = if (tienda.horaPreferida.isNotEmpty())
                "⏰ ${tienda.horaPreferida}" else "Sin hora"

            btnVender.setOnClickListener {
                onVender(tienda)
            }

            btnOpciones.setOnClickListener { view ->
                val popup = PopupMenu(view.context, view)
                popup.inflate(R.menu.menu_tienda_opciones)
                popup.setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        R.id.action_editar -> {
                            onEditar(tienda)
                            true
                        }
                        R.id.action_mapa -> {
                            onMostrarMapa(tienda)
                            true
                        }
                        R.id.action_eliminar -> {
                            onEliminar(tienda)
                            true
                        }
                        else -> false
                    }
                }
                popup.show()
            }
        }
    }
}