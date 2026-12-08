package com.example.bodegalider.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportSelectionTest {

    private fun product(id: String, stock: Int, quiebre: Boolean = false) =
        Product(id = id, barcode = id, name = id, brand = "", stockOnShelf = stock, isOutOfStock = quiebre)

    private val products = listOf(
        product("cero", stock = 0),
        product("quiebre", stock = 4, quiebre = true),
        product("cero_y_quiebre", stock = 0, quiebre = true),
        product("bajo", stock = 2),
        product("ok", stock = 20)
    )

    @Test
    fun soloEnCero() {
        val sel = ReportSelection(quiebre = false, zeroStock = true)
        assertEquals(listOf("cero", "cero_y_quiebre"), products.forReport(sel).map { it.id })
        assertEquals("Reporte de stock 0", sel.title)
    }

    @Test
    fun soloQuiebres() {
        val sel = ReportSelection(quiebre = true, zeroStock = false)
        assertEquals(listOf("quiebre", "cero_y_quiebre"), products.forReport(sel).map { it.id })
        assertEquals("Reporte de quiebres", sel.title)
    }

    @Test
    fun ambosSinRepetir() {
        val sel = ReportSelection(quiebre = true, zeroStock = true)
        assertEquals(listOf("cero", "quiebre", "cero_y_quiebre"), products.forReport(sel).map { it.id })
        assertEquals("Reporte de quiebres y stock 0", sel.title)
    }

    @Test
    fun conStockBajo() {
        val sel = ReportSelection(quiebre = true, zeroStock = true, lowStock = true)
        assertEquals(listOf("cero", "quiebre", "cero_y_quiebre", "bajo"), products.forReport(sel).map { it.id })
        assertEquals("Reporte de quiebres, stock 0 y stock bajo", sel.title)
    }

    @Test
    fun nadaElegido() {
        val sel = ReportSelection(quiebre = false, zeroStock = false, lowStock = false)
        assertTrue(sel.isEmpty)
        assertTrue(products.forReport(sel).isEmpty())
    }
}
