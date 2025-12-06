// EditarTiendaActivity.kt
package com.botarricas.elsol

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.botarricas.elsol.viewmodels.TiendaViewModel
import com.botarricas.elsol.viewmodels.MainViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.botarricas.elsol.data.AppDatabase
import com.botarricas.elsol.repository.BotarricasRepository

class EditarTiendaActivity : AppCompatActivity() {

    private lateinit var viewModel: TiendaViewModel
    private lateinit var repository: BotarricasRepository
    private var tiendaId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_tienda)

        tiendaId = intent.getLongExtra("TIENDA_ID", 0)

        if (tiendaId == 0L) {
            Toast.makeText(this, "Error: Tienda no encontrada", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Configurar Toolbar
        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Editar Tienda"

        // Inicializar
        val factory = MainViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[TiendaViewModel::class.java]
        repository = BotarricasRepository(AppDatabase.getDatabase(application))

        cargarDatosTienda()

        findViewById<MaterialButton>(R.id.btnGuardar).setOnClickListener {
            guardarCambios()
        }
    }

    private fun cargarDatosTienda() {
        CoroutineScope(Dispatchers.IO).launch {
            val tienda = repository.getTiendaById(tiendaId)
            withContext(Dispatchers.Main) {
                tienda?.let {
                    findViewById<TextInputEditText>(R.id.editTextNombre).setText(it.nombre)
                    findViewById<TextInputEditText>(R.id.editTextTelefono).setText(it.telefono)
                    findViewById<TextInputEditText>(R.id.editTextHora).setText(it.horaPreferida)
                    findViewById<TextInputEditText>(R.id.editTextNotas).setText(it.notas)
                }
            }
        }
    }

    private fun guardarCambios() {
        CoroutineScope(Dispatchers.IO).launch {
            val tienda = repository.getTiendaById(tiendaId)
            tienda?.let {
                val tiendaActualizada = it.copy(
                    nombre = findViewById<TextInputEditText>(R.id.editTextNombre).text.toString(),
                    telefono = findViewById<TextInputEditText>(R.id.editTextTelefono).text.toString(),
                    horaPreferida = findViewById<TextInputEditText>(R.id.editTextHora).text.toString(),
                    notas = findViewById<TextInputEditText>(R.id.editTextNotas).text.toString()
                )

                repository.updateTienda(tiendaActualizada)

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@EditarTiendaActivity, "Cambios guardados", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}