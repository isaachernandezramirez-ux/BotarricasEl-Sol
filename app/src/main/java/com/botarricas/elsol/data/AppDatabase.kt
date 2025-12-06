// AppDatabase.kt
package com.botarricas.elsol.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.botarricas.elsol.models.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Tienda::class,
        Producto::class,
        Venta::class,
        DetalleVenta::class,
        Gasto::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tiendaDao(): TiendaDao
    abstract fun productoDao(): ProductoDao
    abstract fun ventaDao(): VentaDao
    abstract fun detalleVentaDao(): DetalleVentaDao
    abstract fun gastoDao(): GastoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "botarricas_database"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database)
                }
            }
        }

        suspend fun populateDatabase(database: AppDatabase) {
            val productoDao = database.productoDao()

            // Productos de ejemplo
            val productosEjemplo = listOf(
                Producto(nombre = "Girasol salada 100g", categoria = "Minitubo", precioVenta = 16.0, precioCompra = 4.5),
                Producto(nombre = "Girasol enchilada 100g", categoria = "Minitubo", precioVenta = 16.0, precioCompra = 4.5),
                Producto(nombre = "Calabaza salada 100g", categoria = "Minitubo", precioVenta = 16.0, precioCompra = 8.5),
                Producto(nombre = "Rusa Salada 100g", categoria = "Mintubo", precioVenta = 16.0, precioCompra = 8.5),
                Producto(nombre = "Cacahuate surtido 120g", categoria = "Minitubo", precioVenta = 16.0, precioCompra = 7.38),
                Producto(nombre = "Cacahuate surtido 200g", categoria = "Tubo", precioVenta = 25.0, precioCompra = 11.5),
                Producto(nombre = "Girasol salada 40g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 2.1),
                Producto(nombre = "Girasol enchilada 40g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 2.1),
                Producto(nombre = "Bombon 20g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 2.18),
                Producto(nombre = "Cacahuate Japones Salado 33g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 2.46),
                Producto(nombre = "Cacahuate Hot Nut 33g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 2.46),
                Producto(nombre = "Cacahuate Queso 33g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 2.46),
                Producto(nombre = "Cacahuate Habanero 33g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 2.46),
                Producto(nombre = "Cacahuate Salado 33g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 2.46),
                Producto(nombre = "Garbanzo Enchilado 33g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 2.46),
                Producto(nombre = "Cacahuate Ajo 33g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 2.64),
                Producto(nombre = "Cacahuate Garapiñado 33g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 2.64),
                Producto(nombre = "Huesito Capulin 33g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 2.64),
                Producto(nombre = "Gomita Tricolor 45g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 3.23),
                Producto(nombre = "Luneta 30g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 2.91),
                Producto(nombre = "Haba Enchilada 33g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 3.36),
                Producto(nombre = "Gomitas Panditas 33g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 3.39),
                Producto(nombre = "Chicharrin Surtido 40", categoria = "Chicharrin", precioVenta = 12.0, precioCompra = 7.7),
                Producto(nombre = "Calabaza Salada 30g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 3.89),
                Producto(nombre = "Rusa Salada 30g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 3.89),
                Producto(nombre = "Churrito", categoria = "Churro", precioVenta = 25.0, precioCompra = 13.75),
                Producto(nombre = "Gomita Tiburon 40g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 3.0),
                Producto(nombre = "Gomita Mango Enchilado 40g", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 3.0),
                Producto(nombre = "Huevitos", categoria = "Bolsa", precioVenta = 6.0, precioCompra = 3.0)
            )

            productosEjemplo.forEach { producto ->
                productoDao.insertProducto(producto)
            }
        }
    }
}

