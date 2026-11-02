package com.example.data.repository

import com.example.data.local.PantryDao
import com.example.data.model.PantryItem
import com.example.data.model.StorageLocation
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

class PantryRepository(private val pantryDao: PantryDao) {

    val activeItems: Flow<List<PantryItem>> = pantryDao.getActiveItems()
    val consumedItems: Flow<List<PantryItem>> = pantryDao.getConsumedItems()
    val wastedItems: Flow<List<PantryItem>> = pantryDao.getWastedItems()

    fun getItemsByLocation(location: StorageLocation): Flow<List<PantryItem>> {
        return pantryDao.getActiveItemsByLocation(location.name)
    }

    fun getExpiringSoonItems(): Flow<List<PantryItem>> {
        val threeDaysAhead = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(3)
        return pantryDao.getItemsExpiringBefore(threeDaysAhead)
    }

    fun getLowStockItems(): Flow<List<PantryItem>> {
        return pantryDao.getLowStockItems()
    }

    suspend fun getLowStockItemsList(): List<PantryItem> {
        return pantryDao.getLowStockItemsList()
    }

    suspend fun insertItem(item: PantryItem): Long {
        return pantryDao.insertItem(item)
    }

    suspend fun updateItem(item: PantryItem) {
        pantryDao.updateItem(item)
    }

    suspend fun markAsConsumed(id: Long) {
        pantryDao.markAsConsumed(id)
    }

    suspend fun markAsWasted(id: Long) {
        pantryDao.markAsWasted(id)
    }

    suspend fun deleteItem(id: Long) {
        pantryDao.deleteItemById(id)
    }

    suspend fun seedSampleDataIfEmpty() {
        // No sample data seeding: clean first-time user inventory
    }
}
