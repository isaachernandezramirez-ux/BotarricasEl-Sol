// AgregarProductoActivity.kt
package com.botarricas.elsol

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.botarricas.elsol.models.Producto
import com.botarricas.elsol.viewmodels.ProductoViewModel
import com.botarricas.elsol.viewmodels.MainViewModelFactory

class AgregarProductoActivity : AppCompatActivity() {

    private lateinit var viewModel: ProductoViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_producto)

        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Agregar Producto"

        val factory = MainViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[ProductoViewModel::class.java]

        // Configurar spinner de categorías
        val spinnerCategoria = findViewById<Spinner>(R.id.spinnerCategoria)
        val categorias = arrayOf("Minitubo", "Tubo", "Bolsa", "Chicles", "Dulces", "Chicharrin", "Churro", "Otro")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categorias)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategoria.adapter = adapter

        findViewById<MaterialButton>(R.id.btnGuardarProducto).setOnClickListener {
            guardarProducto()
        }
    }

    private fun guardarProducto() {
        val nombre = findViewById<TextInputEditText>(R.id.editTextNombreProducto).text.toString()
        val precioVentaStr = findViewById<TextInputEditText>(R.id.editTextPrecioVenta).text.toString()
        val precioCompraStr = findViewById<TextInputEditText>(R.id.editTextPrecioCompra).text.toString()
        val categoria = findViewById<Spinner>(R.id.spinnerCategoria).selectedItem.toString()

        if (nombre.isEmpty()) {
            Toast.makeText(this, "Ingresa el nombre", Toast.LENGTH_SHORT).show()
            return
        }

        val precioVenta = precioVentaStr.toDoubleOrNull() ?: 0.0
        val precioCompra = precioCompraStr.toDoubleOrNull() ?: 0.0

        if (precioVenta <= 0) {
            Toast.makeText(this, "Precio de venta inválido", Toast.LENGTH_SHORT).show()
            return
        }

        val producto = Producto(
            nombre = nombre,
            categoria = categoria,
            precioVenta = precioVenta,
            precioCompra = precioCompra
        )

        viewModel.insertProducto(producto)
        Toast.makeText(this, "Producto agregado", Toast.LENGTH_SHORT).show()
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}