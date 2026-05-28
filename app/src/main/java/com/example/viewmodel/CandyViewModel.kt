package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CandyDatabase
import com.example.data.CandyItem
import com.example.data.CandyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CandyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CandyRepository

    init {
        val database = CandyDatabase.getDatabase(application)
        repository = CandyRepository(database.candyDao())
        
        // Load sample items automatically if database is fresh
        viewModelScope.launch {
            repository.preloadSamplesIfNeeded()
        }
    }

    // Filter properties
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTypeFilter = MutableStateFlow("Todos") // "Todos", "Pieza", "A Granel"
    val selectedTypeFilter: StateFlow<String> = _selectedTypeFilter.asStateFlow()

    // Scanned product details state
    private val _scannedProduct = MutableStateFlow<CandyItem?>(null)
    val scannedProduct: StateFlow<CandyItem?> = _scannedProduct.asStateFlow()

    private val _scanMessage = MutableStateFlow<String?>(null)
    val scanMessage: StateFlow<String?> = _scanMessage.asStateFlow()

    // Combine database stream with local search and category filters
    val filteredCandies: StateFlow<List<CandyItem>> = combine(
        repository.allCandies,
        _searchQuery,
        _selectedTypeFilter
    ) { candies, query, filter ->
        candies.filter { item ->
            val matchesQuery = item.name.contains(query, ignoreCase = true) ||
                    item.sku.contains(query, ignoreCase = true) ||
                    item.barcode.contains(query, ignoreCase = true)

            val matchesType = when (filter) {
                "A Granel" -> item.isBulk
                "Piezas" -> !item.isBulk
                else -> true
            }

            matchesQuery && matchesType
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Quick Stats states
    val totalCount: StateFlow<Int> = repository.allCandies
        .combine(_selectedTypeFilter) { list, _ -> list.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val bulkCount: StateFlow<Int> = repository.allCandies
        .combine(_selectedTypeFilter) { list, _ -> list.count { it.isBulk } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pieceCount: StateFlow<Int> = repository.allCandies
        .combine(_selectedTypeFilter) { list, _ -> list.count { !it.isBulk } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)


    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTypeFilter(filter: String) {
        _selectedTypeFilter.value = filter
    }

    fun saveCandyItem(
        id: Int = 0,
        name: String,
        sku: String,
        barcode: String,
        price: Double,
        isBulk: Boolean,
        bulkUnit: String,
        location: String,
        notes: String
    ) {
        viewModelScope.launch {
            // If barcode is empty, it elegantly fallbacks to SKU automatically
            val finalBarcode = barcode.ifBlank { sku }
            val item = CandyItem(
                id = id,
                name = name.trim(),
                sku = sku.trim(),
                barcode = finalBarcode.trim(),
                price = price,
                isBulk = isBulk,
                bulkUnit = bulkUnit,
                location = location.trim(),
                notes = notes.trim()
            )
            if (id == 0) {
                repository.insert(item)
            } else {
                repository.update(item)
            }
        }
    }

    fun deleteCandyItem(item: CandyItem) {
        viewModelScope.launch {
            repository.deleteById(item.id)
        }
    }

    fun simulateBarcodeScan(code: String) {
        viewModelScope.launch {
            val queryCode = code.trim()
            if (queryCode.isEmpty()) {
                _scannedProduct.value = null
                _scanMessage.value = "Ingresa un SKU o Código de barras válido"
                return@launch
            }

            // Search by barcode first, then SKU
            val itemByBarcode = repository.findByBarcodeDirect(queryCode)
            val item = itemByBarcode ?: repository.findBySkuDirect(queryCode)

            if (item != null) {
                _scannedProduct.value = item
                _scanMessage.value = "¡Producto encontrado exitosamente!"
            } else {
                _scannedProduct.value = null
                _scanMessage.value = "No se encontró ningún producto con el SKU o código: \"$queryCode\""
            }
        }
    }

    fun clearScanResult() {
        _scannedProduct.value = null
        _scanMessage.value = null
    }
}
