// Repository.kt
package com.botarricas.elsol.repository

import androidx.lifecycle.LiveData
import com.botarricas.elsol.data.*
import com.botarricas.elsol.models.*
import java.util.Calendar

class BotarricasRepository(private val database: AppDatabase) {

    private val tiendaDao = database.tiendaDao()
    private val productoDao = database.productoDao()
    private val ventaDao = database.ventaDao()
    private val detalleVentaDao = database.detalleVentaDao()

    // ==================== TIENDAS ====================

    fun getAllTiendasActivas(): LiveData<List<Tienda>> = tiendaDao.getAllTiendasActivas()

    fun getTiendasPorRuta(rutaNumero: Int): LiveData<List<Tienda>> =
        tiendaDao.getTiendasPorRuta(rutaNumero)

    fun getTiendasPorDia(dia: Int): LiveData<List<Tienda>> =
        tiendaDao.getTiendasPorDia(dia)

    fun getTiendasDelDiaActual(): LiveData<List<Tienda>> {
        val diaActual = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        // Convertir de Calendar (1=Domingo) a nuestro formato (1=Lunes)
        val dia = if (diaActual == 1) 7 else diaActual - 1
        return tiendaDao.getTiendasPorDia(dia)
    }

    suspend fun getTiendaById(id: Long): Tienda? = tiendaDao.getTiendaById(id)

    fun buscarTiendas(busqueda: String): LiveData<List<Tienda>> =
        tiendaDao.buscarTiendas(busqueda)

    suspend fun insertTienda(tienda: Tienda): Long = tiendaDao.insertTienda(tienda)

    suspend fun updateTienda(tienda: Tienda) = tiendaDao.updateTienda(tienda)

    suspend fun deleteTienda(tienda: Tienda) = tiendaDao.deleteTienda(tienda)

    suspend fun desactivarTienda(id: Long) = tiendaDao.desactivarTienda(id)

    // ==================== PRODUCTOS ====================

    fun getAllProductosActivos(): LiveData<List<Producto>> =
        productoDao.getAllProductosActivos()

    suspend fun getProductoById(id: Long): Producto? = productoDao.getProductoById(id)

    fun getProductosPorCategoria(categoria: String): LiveData<List<Producto>> =
        productoDao.getProductosPorCategoria(categoria)

    fun buscarProductos(busqueda: String): LiveData<List<Producto>> =
        productoDao.buscarProductos(busqueda)

    suspend fun insertProducto(producto: Producto): Long =
        productoDao.insertProducto(producto)

    suspend fun updateProducto(producto: Producto) = productoDao.updateProducto(producto)

    suspend fun deleteProducto(producto: Producto) = productoDao.deleteProducto(producto)

    // ==================== VENTAS ====================

    fun getAllVentasCompletas(): LiveData<List<VentaCompleta>> =
        ventaDao.getAllVentasCompletas()

    suspend fun getVentaCompleta(id: Long): VentaCompleta? =
        ventaDao.getVentaCompleta(id)

    fun getVentasDelDia(): LiveData<List<VentaCompleta>> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val inicioDelDia = calendar.timeInMillis

        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val finDelDia = calendar.timeInMillis

        return ventaDao.getVentasCompletasPorRango(inicioDelDia, finDelDia)
    }

    fun getVentasPorTienda(tiendaId: Long): LiveData<List<Venta>> =
        ventaDao.getVentasPorTienda(tiendaId)

    suspend fun insertVenta(venta: Venta): Long = ventaDao.insertVenta(venta)

    suspend fun updateVenta(venta: Venta) = ventaDao.updateVenta(venta)

    suspend fun deleteVenta(venta: Venta) = ventaDao.deleteVenta(venta)

    // Crear venta completa con detalles
    suspend fun crearVentaCompleta(
        tiendaId: Long,
        detalles: List<DetalleVenta>,
        observaciones: String = ""
    ): Long {
        val total = detalles.sumOf { it.subtotal }
        val venta = Venta(
            tiendaId = tiendaId,
            total = total,
            observaciones = observaciones,
            completada = true
        )

        val ventaId = ventaDao.insertVenta(venta)

        val detallesConVentaId = detalles.map { it.copy(ventaId = ventaId) }
        detalleVentaDao.insertDetalles(detallesConVentaId)

        return ventaId
    }

    // ==================== REPORTES ====================

    fun getReporteDiario(): LiveData<List<ReporteVentaDiaria>> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val inicioDelDia = calendar.timeInMillis

        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val finDelDia = calendar.timeInMillis

        return ventaDao.getReporteDiario(inicioDelDia, finDelDia)
    }

    fun getProductosMasVendidosHoy(): LiveData<List<ProductoVendido>> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val inicioDelDia = calendar.timeInMillis

        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val finDelDia = calendar.timeInMillis

        return ventaDao.getProductosMasVendidos(inicioDelDia, finDelDia)
    }
    // ==================== GASTOS ====================

    fun getGastosDelDia(inicioDelDia: Long, finDelDia: Long): LiveData<List<Gasto>> =
        database.gastoDao().getGastosPorRango(inicioDelDia, finDelDia)

    suspend fun insertGasto(gasto: Gasto): Long = database.gastoDao().insertGasto(gasto)

    suspend fun deleteGasto(gasto: Gasto) = database.gastoDao().deleteGasto(gasto)

    suspend fun getTotalGastos(inicioDelDia: Long, finDelDia: Long): Double =
        database.gastoDao().getTotalGastos(inicioDelDia, finDelDia) ?: 0.0
}
