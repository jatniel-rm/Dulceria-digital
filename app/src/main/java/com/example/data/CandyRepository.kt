package com.example.data

import kotlinx.coroutines.flow.Flow

class CandyRepository(private val candyDao: CandyDao) {

    val allCandies: Flow<List<CandyItem>> = candyDao.getAllCandies()

    suspend fun insert(candyItem: CandyItem) {
        candyDao.insertCandy(candyItem)
    }

    suspend fun update(candyItem: CandyItem) {
        candyDao.updateCandy(candyItem)
    }

    suspend fun deleteById(id: Int) {
        candyDao.deleteCandyById(id)
    }

    suspend fun findBySkuDirect(sku: String): CandyItem? {
        return candyDao.getCandyBySkuDirect(sku)
    }

    suspend fun findByBarcodeDirect(barcode: String): CandyItem? {
        return candyDao.getCandyByBarcodeDirect(barcode)
    }

    suspend fun count(): Int {
        return candyDao.getCount()
    }

    suspend fun preloadSamplesIfNeeded() {
        if (candyDao.getCount() == 0) {
            val samples = listOf(
                CandyItem(
                    name = "Chocolates Turín Carajillo",
                    sku = "750105531001",
                    barcode = "750105531001",
                    price = 185.00,
                    isBulk = false,
                    bulkUnit = "Pieza",
                    location = "Mesa Gourmet 1",
                    notes = "Chocolates finos Turín rellenos con licor de Carajillo."
                ),
                CandyItem(
                    name = "Gomitas de Oso Panditas",
                    sku = "40010834",
                    barcode = "40010834",
                    price = 22.00,
                    isBulk = true,
                    bulkUnit = "100g",
                    location = "Contenedor Gomitas Isla 2",
                    notes = "Gomitas clásicas de sabores frutales variados, granel."
                ),
                CandyItem(
                    name = "Mazapanes De La Rosa Gigante",
                    sku = "750100061123",
                    barcode = "750100061123",
                    price = 15.00,
                    isBulk = false,
                    bulkUnit = "Pieza",
                    location = "Mesa Dulces Regionales",
                    notes = "Mazapán tradicional de cacahuate tamaño gigante."
                ),
                CandyItem(
                    name = "Mantecadas Típicas de Huamantla",
                    sku = "40040105",
                    barcode = "40040105",
                    price = 45.00,
                    isBulk = false,
                    bulkUnit = "Paquete",
                    location = "Repisa Tlaxcala Estante 1",
                    notes = "Bizcochos tradicionales hechos en la región de Huamantla."
                ),
                CandyItem(
                    name = "Cacahuates Japoneses Nishikawa",
                    sku = "40020111",
                    barcode = "40020111",
                    price = 14.50,
                    isBulk = true,
                    bulkUnit = "100g",
                    location = "Fila Botanera Granel",
                    notes = "Cacahuates con envoltura de harina crujiente salada, granel."
                ),
                CandyItem(
                    name = "Jelly Belly Saborizados Surtidos",
                    sku = "40030522",
                    barcode = "40030522",
                    price = 49.00,
                    isBulk = true,
                    bulkUnit = "100g",
                    location = "Mesa Importados Tolvas",
                    notes = "Gomitas miniatura Jelly Belly importadas con sabores icónicos."
                ),
                CandyItem(
                    name = "Paletas Payaso Ricolino",
                    sku = "750100871021",
                    barcode = "750100871021",
                    price = 26.00,
                    isBulk = false,
                    bulkUnit = "Pieza",
                    location = "Cajas Dulcería",
                    notes = "Paleta icónica de malvavisco cubierta de chocolate con gomitas de ojos."
                ),
                CandyItem(
                    name = "Obleas de Semilla con Cajeta Tlaxcala",
                    sku = "40040103",
                    barcode = "40040103",
                    price = 35.00,
                    isBulk = false,
                    bulkUnit = "Pieza",
                    location = "Repisa Tlaxcala Estante 2",
                    notes = "Obleas tradicionales locales con cajeta artesanal."
                ),
                CandyItem(
                    name = "Kisses de Hershey's Surtidos",
                    sku = "40050119",
                    barcode = "40050119",
                    price = 38.00,
                    isBulk = true,
                    bulkUnit = "100g",
                    location = "Tolva Chocolate Pasillo Central",
                    notes = "Kisses tradicionales surtidos de chocolate con leche y almendra."
                )
            )
            candyDao.insertAll(samples)
        }
    }
}
