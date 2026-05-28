package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "candy_items")
data class CandyItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val sku: String,
    val barcode: String,
    val price: Double,
    val isBulk: Boolean, // true = A granel, false = Al detalle / normal
    val bulkUnit: String, // e.g. "100g", "Kg", "Pieza", "Paquete"
    val location: String, // Location in Dulcería, e.g., "Mesa Central", "Pasillo 4"
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
