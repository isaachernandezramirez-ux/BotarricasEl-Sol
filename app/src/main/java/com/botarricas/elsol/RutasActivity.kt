// RutasActivity.kt
package com.botarricas.elsol

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.botarricas.elsol.models.Tienda
import com.botarricas.elsol.viewmodels.MainViewModel
import com.botarricas.elsol.viewmodels.MainViewModelFactory
import android.view.LayoutInflater
import android.view.ViewGroup

class RutasActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RutasAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rutas)

        // Configurar Toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Rutas"

        // Inicializar ViewModel
        val factory = MainViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]

        // Configurar RecyclerView
        recyclerView = findViewById(R.id.recyclerViewRutas)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = RutasAdapter { rutaNumero ->
            val intent = Intent(this, DetalleTiendasRutaActivity::class.java)
            intent.putExtra("RUTA_NUMERO", rutaNumero)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        // Cargar las 15 rutas
        val rutas = (1..10).toList()
        adapter.submitList(rutas)
    }

    private fun verTiendasDeRuta(rutaNumero: Int) {
        val intent = Intent(this, MapaRutaActivity::class.java)
        intent.putExtra("RUTA_NUMERO", rutaNumero)
        startActivity(intent)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}

class RutasAdapter(
    private val onRutaClick: (Int) -> Unit
) : RecyclerView.Adapter<RutasAdapter.RutaViewHolder>() {

    private var rutas = listOf<Int>()

    // Nombres de las rutas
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

    fun submitList(nuevasRutas: List<Int>) {
        rutas = nuevasRutas
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RutaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ruta, parent, false)
        return RutaViewHolder(view)
    }

    override fun onBindViewHolder(holder: RutaViewHolder, position: Int) {
        holder.bind(rutas[position])
    }

    override fun getItemCount() = rutas.size

    inner class RutaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textRuta: TextView = itemView.findViewById(R.id.textRutaNumero)

        fun bind(rutaNumero: Int) {
            val nombreCompleto = nombresRutas[rutaNumero] ?: "Ruta $rutaNumero"
            textRuta.text = nombreCompleto
            itemView.setOnClickListener { onRutaClick(rutaNumero) }
        }
    }
}

