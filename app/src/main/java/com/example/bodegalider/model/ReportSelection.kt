package com.example.bodegalider.model

/** Qué grupos de productos incluir en el reporte PDF. Un producto entra si cumple cualquiera de los elegidos. */
data class ReportSelection(
    val quiebre: Boolean = true,
    val zeroStock: Boolean = true,
    val lowStock: Boolean = false
) {
    val isEmpty: Boolean
        get() = !quiebre && !zeroStock && !lowStock

    fun includes(product: Product): Boolean =
        (quiebre && product.isQuiebre) || (zeroStock && product.isZeroStock) || (lowStock && product.isLowStock)

    /** Título del reporte según lo elegido, ej: "Reporte de quiebres y stock 0". */
    val title: String
        get() {
            val parts = buildList {
                if (quiebre) add("quiebres")
                if (zeroStock) add("stock 0")
                if (lowStock) add("stock bajo")
            }
            return when (parts.size) {
                0 -> "Reporte de productos"
                1 -> "Reporte de ${parts[0]}"
                else -> "Reporte de ${parts.dropLast(1).joinToString(", ")} y ${parts.last()}"
            }
        }
}

fun List<Product>.forReport(selection: ReportSelection): List<Product> = filter(selection::includes)
