package com.example.bodegalider.model

/** Estados de góndola, del más al menos urgente (el orden se usa para ordenar listas). */
enum class StockStatus(val label: String) {
    QUIEBRE("Quiebre"),
    ZERO_STOCK("Stock 0"),
    LOW("Stock bajo"),
    OK("En góndola")
}

data class Product(
    val id: String,
    val barcode: String,
    val name: String,
    val brand: String,
    val imageUri: String = "", // Foto: en la nube (cloud://), del catálogo o recién tomada en este equipo
    val stockOnShelf: Int = 0, // Cantidad actual en góndola
    val quantityNeeded: Int = 0, // Cantidad faltante por rellenar
    val isOutOfStock: Boolean = false, // Quiebre marcado a mano (no hay en bodega ni viene en camino)
    val aisle: String = "", // Número o nombre de pasillo (ej: "Pasillo 4")
    val locationDetail: String = "", // Detalle (ej: "Cartel 12", "Cabecera", "Isla")
    val lastScannedAt: Long? = null // Fecha y hora del último escaneo (milisegundos), null si nunca se escaneó
) {
    /** Quiebre: solo cuando se marcó a mano; quedar en 0 unidades no lo marca solo. */
    val isQuiebre: Boolean
        get() = isOutOfStock

    /** Sin unidades en góndola. Puede estar también marcado como quiebre. */
    val isZeroStock: Boolean
        get() = stockOnShelf <= 0

    val isLowStock: Boolean
        get() = !isQuiebre && !isZeroStock && stockOnShelf < LOW_STOCK_THRESHOLD

    /** Producto que debe aparecer en la lista de quiebres / reposición. */
    val needsRestock: Boolean
        get() = isQuiebre || isZeroStock || isLowStock || quantityNeeded > RESTOCK_ALERT_THRESHOLD

    val stockStatus: StockStatus
        get() = when {
            isQuiebre -> StockStatus.QUIEBRE
            isZeroStock -> StockStatus.ZERO_STOCK
            isLowStock -> StockStatus.LOW
            else -> StockStatus.OK
        }

    val statusText: String
        get() = stockStatus.label

    val displayName: String
        get() = if (brand.isBlank()) name else "$brand $name"

    val locationText: String
        get() = when {
            aisle.isNotBlank() && locationDetail.isNotBlank() -> "$aisle • $locationDetail"
            aisle.isNotBlank() -> aisle
            locationDetail.isNotBlank() -> locationDetail
            else -> "Ubicación no asignada"
        }

    companion object {
        const val LOW_STOCK_THRESHOLD = 5
        const val RESTOCK_ALERT_THRESHOLD = 5
    }
}
