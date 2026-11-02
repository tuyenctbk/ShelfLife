package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ShoppingListItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingListDao {
    @Query("SELECT * FROM shopping_list_items ORDER BY isPurchased ASC, addedDateMillis DESC")
    fun getAllShoppingItems(): Flow<List<ShoppingListItem>>

    @Query("SELECT * FROM shopping_list_items WHERE isPurchased = 0 ORDER BY addedDateMillis DESC")
    fun getPendingShoppingItems(): Flow<List<ShoppingListItem>>

    @Query("SELECT * FROM shopping_list_items WHERE pantryItemId = :pantryItemId AND isPurchased = 0 LIMIT 1")
    suspend fun findPendingByPantryItemId(pantryItemId: Long): ShoppingListItem?

    @Query("SELECT * FROM shopping_list_items WHERE LOWER(name) = LOWER(:name) AND isPurchased = 0 LIMIT 1")
    suspend fun findPendingByName(name: String): ShoppingListItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItem(item: ShoppingListItem): Long

    @Update
    suspend fun updateShoppingItem(item: ShoppingListItem)

    @Query("UPDATE shopping_list_items SET isPurchased = :purchased WHERE id = :id")
    suspend fun setPurchasedState(id: Long, purchased: Boolean)

    @Query("DELETE FROM shopping_list_items WHERE id = :id")
    suspend fun deleteShoppingItem(id: Long)

    @Query("DELETE FROM shopping_list_items WHERE isPurchased = 1")
    suspend fun deletePurchasedItems()

    @Query("DELETE FROM shopping_list_items")
    suspend fun clearAll()
}
