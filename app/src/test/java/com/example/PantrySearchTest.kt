package com.example

import com.example.data.model.PantryCategory
import com.example.data.model.PantryItem
import com.example.data.model.StorageLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class PantrySearchTest {

    private val sampleItems = listOf(
        PantryItem(
            id = 1L,
            name = "Whole Milk",
            brand = "Horizon Organic",
            category = "Dairy",
            storageLocation = StorageLocation.FRIDGE.name
        ),
        PantryItem(
            id = 2L,
            name = "Large Grade A Eggs",
            brand = "Vital Farms",
            category = "Dairy",
            storageLocation = StorageLocation.FRIDGE.name
        ),
        PantryItem(
            id = 3L,
            name = "Baby Spinach",
            brand = "Organic Girl",
            category = "Produce",
            storageLocation = StorageLocation.FRIDGE.name
        ),
        PantryItem(
            id = 4L,
            name = "Penne Rigate Pasta",
            brand = "Barilla",
            category = "Grains",
            storageLocation = StorageLocation.PANTRY.name
        ),
        PantryItem(
            id = 5L,
            name = "Greek Yogurt Plain",
            brand = "Fage Total 0%",
            category = "Dairy",
            storageLocation = StorageLocation.FRIDGE.name
        ),
        PantryItem(
            id = 6L,
            name = "Frozen Sweet Corn",
            brand = "Birds Eye",
            category = "Frozen",
            storageLocation = StorageLocation.FREEZER.name
        )
    )

    private fun filterItemsByName(items: List<PantryItem>, query: String): List<PantryItem> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return items
        val tokens = trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }
        return items.filter { item ->
            tokens.all { token ->
                item.name.contains(token, ignoreCase = true) ||
                    item.brand.contains(token, ignoreCase = true) ||
                    item.category.contains(token, ignoreCase = true) ||
                    item.barcode.contains(token)
            }
        }
    }

    @Test
    fun testRealTimeSearchByName_exactMatch() {
        val results = filterItemsByName(sampleItems, "Whole Milk")
        assertEquals(1, results.size)
        assertEquals("Whole Milk", results.first().name)
    }

    @Test
    fun testRealTimeSearchByName_partialMatch() {
        val results = filterItemsByName(sampleItems, "Milk")
        assertEquals(1, results.size)
        assertEquals("Whole Milk", results.first().name)
    }

    @Test
    fun testRealTimeSearchByName_caseInsensitive() {
        val results = filterItemsByName(sampleItems, "pAsTa")
        assertEquals(1, results.size)
        assertEquals("Penne Rigate Pasta", results.first().name)
    }

    @Test
    fun testRealTimeSearchByName_withLeadingTrailingWhitespace() {
        val results = filterItemsByName(sampleItems, "   spinach   ")
        assertEquals(1, results.size)
        assertEquals("Baby Spinach", results.first().name)
    }

    @Test
    fun testRealTimeSearchByName_multipleTokens() {
        val results = filterItemsByName(sampleItems, "Greek Yogurt")
        assertEquals(1, results.size)
        assertEquals("Greek Yogurt Plain", results.first().name)
    }

    @Test
    fun testRealTimeSearchByName_noMatchReturnsEmpty() {
        val results = filterItemsByName(sampleItems, "Avocado Toast")
        assertTrue(results.isEmpty())
    }

    @Test
    fun testRealTimeSearchByName_blankQueryReturnsAll() {
        val results = filterItemsByName(sampleItems, "")
        assertEquals(sampleItems.size, results.size)
    }

    @Test
    fun testRealTimeSearchByName_spaceOnlyReturnsAll() {
        val results = filterItemsByName(sampleItems, "   ")
        assertEquals(sampleItems.size, results.size)
    }
}
