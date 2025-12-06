// MainViewModel.kt
package com.botarricas.elsol.viewmodels

import android.app.Application
import androidx.lifecycle.*
import com.botarricas.elsol.data.AppDatabase
import com.botarricas.elsol.models.*
import com.botarricas.elsol.repository.BotarricasRepository
import kotlinx.coroutines.launch
import java.util.Calendar

// Factory para crear ViewModels - CORREGIDO
class MainViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                MainViewModel(application) as T
            }
            modelClass.isAssignableFrom(TiendaViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                TiendaViewModel(application) as T
            }
            modelClass.isAssignableFrom(ProductoViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                ProductoViewModel(application) as T
            }
            modelClass.isAssignableFrom(VentaViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                VentaViewModel(application) as T
            }
            modelClass.isAssignableFrom(GastoViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                GastoViewModel(application) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

// ViewModel Principal
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BotarricasRepository

    val tiendasDelDia: LiveData<List<Tienda>>
    val reporteDelDia: LiveData<List<ReporteVentaDiaria>>
    val productosMasVendidos: LiveData<List<ProductoVendido>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = BotarricasRepository(database)

        tiendasDelDia = repository.getTiendasDelDiaActual()
        reporteDelDia = repository.getReporteDiario()
        productosMasVendidos = repository.getProductosMasVendidosHoy()
    }

    fun getAllTiendas(): LiveData<List<Tienda>> = repository.getAllTiendasActivas()

    fun getTiendasPorRuta(rutaNumero: Int): LiveData<List<Tienda>> =
        repository.getTiendasPorRuta(rutaNumero)
}

// ViewModel para Tiendas
class TiendaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BotarricasRepository

    val todasLasTiendas: LiveData<List<Tienda>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = BotarricasRepository(database)
        todasLasTiendas = repository.getAllTiendasActivas()
    }

    fun getTiendasPorRuta(rutaNumero: Int): LiveData<List<Tienda>> =
        repository.getTiendasPorRuta(rutaNumero)

    fun buscarTiendas(busqueda: String): LiveData<List<Tienda>> =
        repository.buscarTiendas(busqueda)

    fun insertTienda(tienda: Tienda) = viewModelScope.launch {
        repository.insertTienda(tienda)
    }

    fun updateTienda(tienda: Tienda) = viewModelScope.launch {
        repository.updateTienda(tienda)
    }

    fun deleteTienda(tienda: Tienda) = viewModelScope.launch {
        repository.deleteTienda(tienda)
    }
}

// ViewModel para Productos
class ProductoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BotarricasRepository

    val todosLosProductos: LiveData<List<Producto>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = BotarricasRepository(database)
        todosLosProductos = repository.getAllProductosActivos()
    }

    fun getProductosPorCategoria(categoria: String): LiveData<List<Producto>> =
        repository.getProductosPorCategoria(categoria)

    fun buscarProductos(busqueda: String): LiveData<List<Producto>> =
        repository.buscarProductos(busqueda)

    fun insertProducto(producto: Producto) = viewModelScope.launch {
        repository.insertProducto(producto)
    }

    fun updateProducto(producto: Producto) = viewModelScope.launch {
        repository.updateProducto(producto)
    }

    fun deleteProducto(producto: Producto) = viewModelScope.launch {
        repository.deleteProducto(producto)
    }
}

// ViewModel para Ventas
class VentaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BotarricasRepository

    val ventasDelDia: LiveData<List<VentaCompleta>>

    // Para la venta actual en proceso
    private val _productosEnCarrito = MutableLiveData<MutableList<DetalleVenta>>(mutableListOf())
    val productosEnCarrito: LiveData<MutableList<DetalleVenta>> = _productosEnCarrito

    private val _totalVenta = MutableLiveData<Double>(0.0)
    val totalVenta: LiveData<Double> = _totalVenta

    init {
        val database = AppDatabase.getDatabase(application)
        repository = BotarricasRepository(database)
        ventasDelDia = repository.getVentasDelDia()
    }

    fun agregarProductoACarrito(producto: Producto, cantidad: Int) {
        val detalles = _productosEnCarrito.value ?: mutableListOf()

        val detalleExistente = detalles.find { it.productoId == producto.id }

        if (detalleExistente != null) {
            // Actualizar cantidad
            val index = detalles.indexOf(detalleExistente)
            detalles[index] = detalleExistente.copy(
                cantidad = detalleExistente.cantidad + cantidad,
                subtotal = (detalleExistente.cantidad + cantidad) * producto.precioVenta
            )
        } else {
            // Agregar nuevo
            val nuevoDetalle = DetalleVenta(
                ventaId = 0, // Se asignará al guardar
                productoId = producto.id,
                cantidad = cantidad,
                precioUnitario = producto.precioVenta,
                subtotal = cantidad * producto.precioVenta
            )
            detalles.add(nuevoDetalle)
        }

        _productosEnCarrito.value = detalles
        calcularTotal()
    }

    fun eliminarProductoDeCarrito(productoId: Long) {
        val detalles = _productosEnCarrito.value ?: mutableListOf()
        detalles.removeAll { it.productoId == productoId }
        _productosEnCarrito.value = detalles
        calcularTotal()
    }

    fun actualizarCantidadProducto(productoId: Long, nuevaCantidad: Int) {
        val detalles = _productosEnCarrito.value ?: mutableListOf()
        val detalle = detalles.find { it.productoId == productoId }

        if (detalle != null) {
            val index = detalles.indexOf(detalle)
            detalles[index] = detalle.copy(
                cantidad = nuevaCantidad,
                subtotal = nuevaCantidad * detalle.precioUnitario
            )
            _productosEnCarrito.value = detalles
            calcularTotal()
        }
    }

    private fun calcularTotal() {
        val total = _productosEnCarrito.value?.sumOf { it.subtotal } ?: 0.0
        _totalVenta.value = total
    }

    fun guardarVenta(tiendaId: Long, observaciones: String = "", onSuccess: () -> Unit) {
        val detalles = _productosEnCarrito.value ?: mutableListOf()

        if (detalles.isEmpty()) {
            return
        }

        viewModelScope.launch {
            try {
                repository.crearVentaCompleta(tiendaId, detalles, observaciones)
                limpiarCarrito()
                onSuccess()
            } catch (e: Exception) {
                // Manejar error
                e.printStackTrace()
            }
        }
    }

    fun limpiarCarrito() {
        _productosEnCarrito.value = mutableListOf()
        _totalVenta.value = 0.0
    }

    fun getVentasPorTienda(tiendaId: Long): LiveData<List<Venta>> =
        repository.getVentasPorTienda(tiendaId)
}

// ViewModel para Gastos
class GastoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BotarricasRepository

    val gastosDelDia: LiveData<List<Gasto>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = BotarricasRepository(database)

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val inicioDelDia = calendar.timeInMillis

        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val finDelDia = calendar.timeInMillis

        gastosDelDia = repository.getGastosDelDia(inicioDelDia, finDelDia)
    }

    fun insertGasto(gasto: Gasto) = viewModelScope.launch {
        repository.insertGasto(gasto)
    }

    fun deleteGasto(gasto: Gasto) = viewModelScope.launch {
        repository.deleteGasto(gasto)
    }
}