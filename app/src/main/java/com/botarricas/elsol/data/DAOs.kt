// DAOs.kt
package com.botarricas.elsol.data

import androidx.lifecycle.LiveData
import androidx.room.*
import com.botarricas.elsol.models.*

@Dao
interface TiendaDao {
    @Query("SELECT * FROM tiendas WHERE activa = 1 ORDER BY nombre ASC")
    fun getAllTiendasActivas(): LiveData<List<Tienda>>

    @Query("SELECT * FROM tiendas WHERE rutaNumero = :rutaNumero AND activa = 1 ORDER BY horaPreferida ASC")
    fun getTiendasPorRuta(rutaNumero: Int): LiveData<List<Tienda>>

    @Query("SELECT * FROM tiendas WHERE diaVisita = :dia AND activa = 1 ORDER BY rutaNumero, horaPreferida ASC")
    fun getTiendasPorDia(dia: Int): LiveData<List<Tienda>>

    @Query("SELECT * FROM tiendas WHERE id = :id")
    suspend fun getTiendaById(id: Long): Tienda?

    @Query("SELECT * FROM tiendas WHERE nombre LIKE '%' || :busqueda || '%' AND activa = 1")
    fun buscarTiendas(busqueda: String): LiveData<List<Tienda>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTienda(tienda: Tienda): Long

    @Update
    suspend fun updateTienda(tienda: Tienda)

    @Delete
    suspend fun deleteTienda(tienda: Tienda)

    @Query("UPDATE tiendas SET activa = 0 WHERE id = :id")
    suspend fun desactivarTienda(id: Long)
}

@Dao
interface ProductoDao {
    @Query("SELECT * FROM productos WHERE activo = 1 ORDER BY nombre ASC")
    fun getAllProductosActivos(): LiveData<List<Producto>>

    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun getProductoById(id: Long): Producto?

    @Query("SELECT * FROM productos WHERE categoria = :categoria AND activo = 1 ORDER BY nombre ASC")
    fun getProductosPorCategoria(categoria: String): LiveData<List<Producto>>

    @Query("SELECT * FROM productos WHERE nombre LIKE '%' || :busqueda || '%' AND activo = 1")
    fun buscarProductos(busqueda: String): LiveData<List<Producto>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducto(producto: Producto): Long

    @Update
    suspend fun updateProducto(producto: Producto)

    @Delete
    suspend fun deleteProducto(producto: Producto)
}

@Dao
interface VentaDao {
    @Transaction
    @Query("SELECT * FROM ventas ORDER BY fecha DESC")
    fun getAllVentasCompletas(): LiveData<List<VentaCompleta>>

    @Transaction
    @Query("SELECT * FROM ventas WHERE id = :id")
    suspend fun getVentaCompleta(id: Long): VentaCompleta?

    @Query("SELECT * FROM ventas WHERE fecha >= :fechaInicio AND fecha <= :fechaFin ORDER BY fecha DESC")
    fun getVentasPorRango(fechaInicio: Long, fechaFin: Long): LiveData<List<Venta>>

    @Transaction
    @Query("SELECT * FROM ventas WHERE fecha >= :fechaInicio AND fecha <= :fechaFin ORDER BY fecha DESC")
    fun getVentasCompletasPorRango(fechaInicio: Long, fechaFin: Long): LiveData<List<VentaCompleta>>

    @Query("SELECT * FROM ventas WHERE tiendaId = :tiendaId ORDER BY fecha DESC")
    fun getVentasPorTienda(tiendaId: Long): LiveData<List<Venta>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVenta(venta: Venta): Long

    @Update
    suspend fun updateVenta(venta: Venta)

    @Delete
    suspend fun deleteVenta(venta: Venta)

    // Reporte del día
    @Query("""
        SELECT DATE(fecha/1000, 'unixepoch') as fecha,
               COUNT(*) as totalVentas,
               SUM(total) as montoTotal,
               COUNT(DISTINCT tiendaId) as tiendasVisitadas
        FROM ventas 
        WHERE fecha >= :fechaInicio AND fecha <= :fechaFin AND completada = 1
        GROUP BY DATE(fecha/1000, 'unixepoch')
    """)
    fun getReporteDiario(fechaInicio: Long, fechaFin: Long): LiveData<List<ReporteVentaDiaria>>

    // Productos más vendidos
    @Query("""
        SELECT p.nombre as productoNombre,
               SUM(dv.cantidad) as cantidadTotal,
               SUM(dv.subtotal) as montoTotal
        FROM detalle_ventas dv
        INNER JOIN productos p ON dv.productoId = p.id
        INNER JOIN ventas v ON dv.ventaId = v.id
        WHERE v.fecha >= :fechaInicio AND v.fecha <= :fechaFin AND v.completada = 1
        GROUP BY p.id
        ORDER BY cantidadTotal DESC
        LIMIT 10
    """)
    fun getProductosMasVendidos(fechaInicio: Long, fechaFin: Long): LiveData<List<ProductoVendido>>
}

@Dao
interface DetalleVentaDao {
    @Query("SELECT * FROM detalle_ventas WHERE ventaId = :ventaId")
    fun getDetallesPorVenta(ventaId: Long): LiveData<List<DetalleVenta>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDetalle(detalle: DetalleVenta): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDetalles(detalles: List<DetalleVenta>)

    @Update
    suspend fun updateDetalle(detalle: DetalleVenta)

    @Delete
    suspend fun deleteDetalle(detalle: DetalleVenta)

    @Query("DELETE FROM detalle_ventas WHERE ventaId = :ventaId")
    suspend fun deleteDetallesPorVenta(ventaId: Long)
}

@Dao
interface GastoDao {
    @Query("SELECT * FROM gastos WHERE fecha >= :fechaInicio AND fecha <= :fechaFin ORDER BY fecha DESC")
    fun getGastosPorRango(fechaInicio: Long, fechaFin: Long): LiveData<List<Gasto>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGasto(gasto: Gasto): Long

    @Delete
    suspend fun deleteGasto(gasto: Gasto)

    @Query("SELECT SUM(monto) FROM gastos WHERE fecha >= :fechaInicio AND fecha <= :fechaFin")
    suspend fun getTotalGastos(fechaInicio: Long, fechaFin: Long): Double?
}