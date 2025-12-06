// Models.kt
package com.botarricas.elsol.models

import androidx.room.*

// Entidad Tienda
@Entity(tableName = "tiendas")
data class Tienda(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val direccion: String,
    val latitud: Double,
    val longitud: Double,
    val telefono: String = "",
    val diaVisita: Int, // 1-7 (Lunes-Domingo), pueden tener múltiples días
    val rutaNumero: Int, // 1-15
    val nombreRuta: String = "", // NUEVO: nombre personalizado de la ruta
    val horaPreferida: String = "",
    val notas: String = "",
    val activa: Boolean = true,
    val fechaRegistro: Long = System.currentTimeMillis()
)

// Entidad Producto
@Entity(tableName = "productos")
data class Producto(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val descripcion: String = "",
    val precioVenta: Double,
    val precioCompra: Double = 0.0,
    val codigoBarras: String = "",
    val categoria: String = "",
    val stock: Int = 0,
    val activo: Boolean = true
)

// Entidad Venta
@Entity(
    tableName = "ventas",
    foreignKeys = [
        ForeignKey(
            entity = Tienda::class,
            parentColumns = ["id"],
            childColumns = ["tiendaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tiendaId")]
)
data class Venta(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tiendaId: Long,
    val fecha: Long = System.currentTimeMillis(),
    val total: Double,
    val observaciones: String = "",
    val completada: Boolean = false
)

// Entidad Detalle de Venta
@Entity(
    tableName = "detalle_ventas",
    foreignKeys = [
        ForeignKey(
            entity = Venta::class,
            parentColumns = ["id"],
            childColumns = ["ventaId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Producto::class,
            parentColumns = ["id"],
            childColumns = ["productoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("ventaId"), Index("productoId")]
)
data class DetalleVenta(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val ventaId: Long,
    val productoId: Long,
    val cantidad: Int,
    val precioUnitario: Double,
    val subtotal: Double
)

// Data class para consultas con relaciones
data class VentaCompleta(
    @Embedded val venta: Venta,
    @Relation(
        parentColumn = "tiendaId",
        entityColumn = "id"
    )
    val tienda: Tienda,
    @Relation(
        parentColumn = "id",
        entityColumn = "ventaId",
        entity = DetalleVenta::class
    )
    val detalles: List<DetalleConProducto>
)

data class DetalleConProducto(
    @Embedded val detalle: DetalleVenta,
    @Relation(
        parentColumn = "productoId",
        entityColumn = "id"
    )
    val producto: Producto
)

// Data class para reporte diario
data class ReporteVentaDiaria(
    val fecha: String,
    val totalVentas: Int,
    val montoTotal: Double,
    val tiendasVisitadas: Int
)

data class ProductoVendido(
    val productoNombre: String,
    val cantidadTotal: Int,
    val montoTotal: Double
)

// Entidad para gastos adicionales
@Entity(tableName = "gastos")
data class Gasto(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val concepto: String, // "Gasolina", "Insumos", "Comida", etc.
    val monto: Double,
    val fecha: Long = System.currentTimeMillis(),
    val notas: String = ""
)

// Configuración de Rutas
data class ConfiguracionRuta(
    @PrimaryKey
    val rutaNumero: Int,
    val nombreRuta: String
)