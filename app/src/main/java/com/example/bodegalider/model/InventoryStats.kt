package com.example.bodegalider.model

import kotlin.math.roundToInt

/** Resumen del estado de la góndola, calculado a partir de la lista de productos. */
data class InventoryStats(
    val total: Int = 0,
    val quiebre: Int = 0, // Marcados como quiebre
    val zeroStock: Int = 0, // En 0 unidades sin marcar como quiebre
    val lowStock: Int = 0,
    val withoutUnits: Int = 0, // Todos los que tienen 0 unidades, estén o no en quiebre
    val unitsToRestock: Int = 0
) {
    val healthy: Int
        get() = total - quiebre - zeroStock - lowStock

    /** Porcentaje de productos con unidades en góndola (0-100). */
    val availabilityPercent: Int
        get() = if (total == 0) 100 else (((total - withoutUnits) * 100f) / total).roundToInt()

    companion object {
        fun from(products: List<Product>): InventoryStats = InventoryStats(
            total = products.size,
            quiebre = products.count { it.stockStatus == StockStatus.QUIEBRE },
            zeroStock = products.count { it.stockStatus == StockStatus.ZERO_STOCK },
            lowStock = products.count { it.stockStatus == StockStatus.LOW },
            withoutUnits = products.count { it.isZeroStock },
            unitsToRestock = products.filter { it.needsRestock }.sumOf { it.quantityNeeded }
        )
    }
}
