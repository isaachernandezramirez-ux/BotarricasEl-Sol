// GastosActivity.kt
package com.botarricas.elsol

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.botarricas.elsol.models.Gasto
import com.botarricas.elsol.viewmodels.GastoViewModel
import com.botarricas.elsol.viewmodels.MainViewModelFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.*

class GastosActivity : AppCompatActivity() {

    private lateinit var viewModel: GastoViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: GastosAdapter
    private lateinit var textTotalGastos: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gastos)

        // Configurar Toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Gastos"

        // Inicializar ViewModel
        val factory = MainViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[GastoViewModel::class.java]

        // Inicializar vistas
        textTotalGastos = findViewById(R.id.textTotalGastos)

        // Configurar RecyclerView
        recyclerView = findViewById(R.id.recyclerViewGastos)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = GastosAdapter(
            onEliminar = { gasto ->
                confirmarEliminar(gasto)
            }
        )
        recyclerView.adapter = adapter

        // Observar gastos del día
        viewModel.gastosDelDia.observe(this) { gastos ->
            adapter.submitList(gastos)

            val total = gastos.sumOf { it.monto }
            textTotalGastos.text = "Total Gastos: $${String.format("%.2f", total)}"
        }

        // FAB para agregar gasto
        findViewById<FloatingActionButton>(R.id.fabAgregarGasto).setOnClickListener {
            mostrarDialogoAgregarGasto()
        }
    }

    private fun mostrarDialogoAgregarGasto() {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.dialog_agregar_gasto, null)

        val spinnerConcepto = dialogView.findViewById<Spinner>(R.id.spinnerConcepto)
        val editTextMonto = dialogView.findViewById<TextInputEditText>(R.id.editTextMonto)
        val editTextNotas = dialogView.findViewById<TextInputEditText>(R.id.editTextNotas)

        // Configurar spinner de conceptos
        val conceptos = arrayOf("Gasolina", "Peaje", "Comida", "Estacionamiento", "Insumos", "Mantenimiento", "Otro")
        val adapterConceptos = ArrayAdapter(this, android.R.layout.simple_spinner_item, conceptos)
        adapterConceptos.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerConcepto.adapter = adapterConceptos

        AlertDialog.Builder(this)
            .setTitle("Registrar Gasto")
            .setView(dialogView)
            .setPositiveButton("Guardar") { _, _ ->
                val concepto = spinnerConcepto.selectedItem.toString()
                val montoStr = editTextMonto.text.toString()
                val notas = editTextNotas.text.toString()

                if (montoStr.isEmpty()) {
                    Toast.makeText(this, "Ingresa el monto", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val monto = montoStr.toDoubleOrNull() ?: 0.0

                if (monto <= 0) {
                    Toast.makeText(this, "Monto inválido", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val gasto = Gasto(
                    concepto = concepto,
                    monto = monto,
                    notas = notas
                )

                viewModel.insertGasto(gasto)
                Toast.makeText(this, "Gasto registrado", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarEliminar(gasto: Gasto) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Gasto")
            .setMessage("¿Eliminar ${gasto.concepto} por $${String.format("%.2f", gasto.monto)}?")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.deleteGasto(gasto)
                Toast.makeText(this, "Gasto eliminado", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}

// Adapter para gastos
class GastosAdapter(
    private val onEliminar: (Gasto) -> Unit
) : RecyclerView.Adapter<GastosAdapter.GastoViewHolder>() {

    private var gastos = listOf<Gasto>()

    fun submitList(nuevosGastos: List<Gasto>) {
        gastos = nuevosGastos
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GastoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gasto, parent, false)
        return GastoViewHolder(view)
    }

    override fun onBindViewHolder(holder: GastoViewHolder, position: Int) {
        holder.bind(gastos[position])
    }

    override fun getItemCount() = gastos.size

    inner class GastoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textConcepto: TextView = itemView.findViewById(R.id.textConcepto)
        private val textMonto: TextView = itemView.findViewById(R.id.textMonto)
        private val textFecha: TextView = itemView.findViewById(R.id.textFecha)
        private val textNotas: TextView = itemView.findViewById(R.id.textNotas)
        private val btnEliminar: MaterialButton = itemView.findViewById(R.id.btnEliminar)

        fun bind(gasto: Gasto) {
            textConcepto.text = gasto.concepto
            textMonto.text = "$${String.format("%.2f", gasto.monto)}"
            textFecha.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(gasto.fecha))

            if (gasto.notas.isNotEmpty()) {
                textNotas.visibility = View.VISIBLE
                textNotas.text = gasto.notas
            } else {
                textNotas.visibility = View.GONE
            }

            btnEliminar.setOnClickListener {
                onEliminar(gasto)
            }
        }
    }
}