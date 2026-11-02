package com.example

import com.example.data.model.PantryItem
import com.example.data.model.ShoppingListItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingListTest {

    @Test
    fun testLowStockTriggersShoppingListNeeded() {
        val lowItem = PantryItem(
            name = "Greek Yogurt",
            quantity = 0.5,
            lowStockThreshold = 1.0
        )
        assertTrue(lowItem.isLowStock())

        val sufficientItem = PantryItem(
            name = "Spaghetti",
            quantity = 3.0,
            lowStockThreshold = 1.0
        )
        assertFalse(sufficientItem.isLowStock())
    }

    @Test
    fun testShoppingListItemRestockCalculation() {
        val existingPantryItem = PantryItem(
            id = 10L,
            name = "Milk",
            quantity = 0.0,
            lowStockThreshold = 1.0
        )

        val shoppingListItem = ShoppingListItem(
            pantryItemId = existingPantryItem.id,
            name = existingPantryItem.name,
            quantityNeeded = 1.0,
            unit = "gal"
        )

        val restockedPantryItem = existingPantryItem.copy(
            quantity = existingPantryItem.quantity + shoppingListItem.quantityNeeded,
            isConsumed = false,
            isWasted = false
        )

        assertEquals(1.0, restockedPantryItem.quantity, 0.001)
        assertFalse(restockedPantryItem.isConsumed)
        assertFalse(restockedPantryItem.isWasted)
    }

    @Test
    fun testShoppingListPurchasedStateFilter() {
        val items = listOf(
            ShoppingListItem(id = 1, name = "Eggs", isPurchased = false),
            ShoppingListItem(id = 2, name = "Butter", isPurchased = true),
            ShoppingListItem(id = 3, name = "Bread", isPurchased = false)
        )

        val pending = items.filter { !it.isPurchased }
        val completed = items.filter { it.isPurchased }

        assertEquals(2, pending.size)
        assertEquals(1, completed.size)
        assertEquals("Butter", completed.first().name)
    }
}
