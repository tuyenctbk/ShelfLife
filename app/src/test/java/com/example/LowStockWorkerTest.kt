package com.example

import com.example.data.model.PantryItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LowStockWorkerTest {

    @Test
    fun testIsLowStock_whenQuantityEqualsOrBelowThreshold() {
        val lowStockItem = PantryItem(
            name = "Milk",
            quantity = 1.0,
            lowStockThreshold = 1.0
        )
        assertTrue(lowStockItem.isLowStock())

        val veryLowStockItem = PantryItem(
            name = "Butter",
            quantity = 0.5,
            lowStockThreshold = 1.0
        )
        assertTrue(veryLowStockItem.isLowStock())
    }

    @Test
    fun testIsLowStock_whenQuantityAboveThreshold() {
        val sufficientItem = PantryItem(
            name = "Eggs",
            quantity = 12.0,
            lowStockThreshold = 2.0
        )
        assertFalse(sufficientItem.isLowStock())
    }

    @Test
    fun testIsLowStock_whenItemConsumedOrWasted() {
        val consumedLowItem = PantryItem(
            name = "Juice",
            quantity = 0.5,
            lowStockThreshold = 1.0,
            isConsumed = true
        )
        assertFalse(consumedLowItem.isLowStock())

        val wastedLowItem = PantryItem(
            name = "Cheese",
            quantity = 0.5,
            lowStockThreshold = 1.0,
            isWasted = true
        )
        assertFalse(wastedLowItem.isLowStock())
    }

    @Test
    fun testLowStockItemsFiltering() {
        val items = listOf(
            PantryItem(id = 1, name = "Milk", quantity = 0.5, lowStockThreshold = 1.0),
            PantryItem(id = 2, name = "Eggs", quantity = 12.0, lowStockThreshold = 2.0),
            PantryItem(id = 3, name = "Bread", quantity = 1.0, lowStockThreshold = 1.0),
            PantryItem(id = 4, name = "Apples", quantity = 0.5, lowStockThreshold = 1.0, isConsumed = true)
        )

        val lowStockList = items.filter { it.isLowStock() }
        assertEquals(2, lowStockList.size)
        assertEquals(listOf("Milk", "Bread"), lowStockList.map { it.name })
    }
}
