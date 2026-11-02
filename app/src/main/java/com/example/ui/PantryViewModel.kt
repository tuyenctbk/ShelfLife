package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.MealRecipe
import com.example.data.model.PantryItem
import com.example.data.model.StorageLocation
import com.example.data.repository.FoodApiRepository
import com.example.data.repository.PantryRepository
import com.example.data.model.ShoppingListItem
import com.example.data.repository.ShoppingListRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PantryViewModel(application: Application) : AndroidViewModel(application) {

    private val pantryRepository: PantryRepository
    private val shoppingListRepository: ShoppingListRepository
    private val foodApiRepository = FoodApiRepository()
    val engagementManager = com.example.ui.engagement.EngagementManager(application)

    init {
        val db = AppDatabase.getDatabase(application)
        pantryRepository = PantryRepository(db.pantryDao())
        shoppingListRepository = ShoppingListRepository(db.shoppingListDao())
        viewModelScope.launch {
            pantryRepository.seedSampleDataIfEmpty()
            pantryRepository.activeItems.collect { items ->
                shoppingListRepository.autoSyncPantryItems(items)
            }
        }
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedLocation = MutableStateFlow<StorageLocation?>(null)
    val selectedLocation: StateFlow<StorageLocation?> = _selectedLocation.asStateFlow()

    private val _selectedCategory = MutableStateFlow<com.example.data.model.PantryCategory?>(null)
    val selectedCategory: StateFlow<com.example.data.model.PantryCategory?> = _selectedCategory.asStateFlow()

    val rawActiveItems: StateFlow<List<PantryItem>> = pantryRepository.activeItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expiringSoonItems: StateFlow<List<PantryItem>> = pantryRepository.getExpiringSoonItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockItems: StateFlow<List<PantryItem>> = pantryRepository.getLowStockItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val consumedItems: StateFlow<List<PantryItem>> = pantryRepository.consumedItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wastedItems: StateFlow<List<PantryItem>> = pantryRepository.wastedItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shoppingListItems: StateFlow<List<ShoppingListItem>> = shoppingListRepository.allShoppingItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingShoppingItems: StateFlow<List<ShoppingListItem>> = shoppingListRepository.pendingShoppingItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _showOnlyLowStock = MutableStateFlow(false)
    val showOnlyLowStock: StateFlow<Boolean> = _showOnlyLowStock.asStateFlow()

    // Combined filtered pantry items by search query, storage location, food category/type, and low stock threshold
    val filteredItems: StateFlow<List<PantryItem>> = combine(
        rawActiveItems,
        _searchQuery,
        _selectedLocation,
        _selectedCategory,
        _showOnlyLowStock
    ) { items, query, location, category, lowStockOnly ->
        val trimmed = query.trim()
        items.filter { item ->
            val matchesQuery = if (trimmed.isBlank()) {
                true
            } else {
                val tokens = trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }
                tokens.isEmpty() || tokens.all { token ->
                    item.name.contains(token, ignoreCase = true) ||
                        item.brand.contains(token, ignoreCase = true) ||
                        item.category.contains(token, ignoreCase = true) ||
                        item.barcode.contains(token)
                }
            }
            val matchesLocation = location == null || item.storageLocation == location.name
            val matchesCategory = category == null || item.getPantryCategory() == category
            val matchesLowStock = !lowStockOnly || item.isLowStock()
            matchesQuery && matchesLocation && matchesCategory && matchesLowStock
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Scanner state
    private val _isSearchingBarcode = MutableStateFlow(false)
    val isSearchingBarcode: StateFlow<Boolean> = _isSearchingBarcode.asStateFlow()

    private val _scannedItem = MutableStateFlow<PantryItem?>(null)
    val scannedItem: StateFlow<PantryItem?> = _scannedItem.asStateFlow()

    private val _scanError = MutableStateFlow<String?>(null)
    val scanError: StateFlow<String?> = _scanError.asStateFlow()

    // Recipes state
    private val _matchedRecipes = MutableStateFlow<List<MealRecipe>>(emptyList())
    val matchedRecipes: StateFlow<List<MealRecipe>> = _matchedRecipes.asStateFlow()

    private val _isLoadingRecipes = MutableStateFlow(false)
    val isLoadingRecipes: StateFlow<Boolean> = _isLoadingRecipes.asStateFlow()

    private val _selectedRecipeForDetail = MutableStateFlow<MealRecipe?>(null)
    val selectedRecipeForDetail: StateFlow<MealRecipe?> = _selectedRecipeForDetail.asStateFlow()

    private val _selectedItemForDetail = MutableStateFlow<PantryItem?>(null)
    val selectedItemForDetail: StateFlow<PantryItem?> = _selectedItemForDetail.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    private val _postOperationSavedItem = MutableStateFlow<String?>(null)
    val postOperationSavedItem: StateFlow<String?> = _postOperationSavedItem.asStateFlow()

    private val _celebrateMilestone = MutableStateFlow<Int?>(null)
    val celebrateMilestone: StateFlow<Int?> = _celebrateMilestone.asStateFlow()

    fun dismissPostOperationSuccess() {
        _postOperationSavedItem.value = null
    }

    fun dismissMilestoneCelebration() {
        val milestone = _celebrateMilestone.value
        if (milestone != null) {
            engagementManager.onMilestoneCelebrated(milestone)
        }
        _celebrateMilestone.value = null
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedLocation(location: StorageLocation?) {
        _selectedLocation.value = location
    }

    fun setSelectedCategory(category: com.example.data.model.PantryCategory?) {
        _selectedCategory.value = category
    }

    fun setShowOnlyLowStock(show: Boolean) {
        _showOnlyLowStock.value = show
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedLocation.value = null
        _selectedCategory.value = null
        _showOnlyLowStock.value = false
    }

    fun triggerLowStockCheckNow(context: android.content.Context) {
        viewModelScope.launch {
            com.example.worker.LowStockWorker.triggerImmediateCheck(context)
            val currentLowCount = pantryRepository.getLowStockItemsList().size
            _userMessage.value = getApplication<Application>().getString(
                com.example.R.string.msg_low_stock_check_result,
                currentLowCount
            )
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun clearScannedItem() {
        _scannedItem.value = null
        _scanError.value = null
    }

    fun selectRecipeForDetail(recipe: MealRecipe?) {
        _selectedRecipeForDetail.value = recipe
    }

    fun selectItemForDetail(item: PantryItem?) {
        _selectedItemForDetail.value = item
    }

    fun searchBarcode(barcode: String, onResult: ((PantryItem?) -> Unit)? = null) {
        val trimmed = barcode.trim()
        if (trimmed.isBlank()) return

        _isSearchingBarcode.value = true
        _scanError.value = null

        viewModelScope.launch {
            val result = foodApiRepository.fetchProductByBarcode(trimmed)
            _isSearchingBarcode.value = false
            if (result.isSuccess) {
                val item = result.getOrNull()
                _scannedItem.value = item
                onResult?.invoke(item)
            } else {
                val fallbackErr = getApplication<Application>().getString(com.example.R.string.msg_product_not_found)
                _scanError.value = result.exceptionOrNull()?.localizedMessage ?: fallbackErr
                onResult?.invoke(null)
            }
        }
    }

    fun savePantryItem(item: PantryItem) {
        viewModelScope.launch {
            val id = pantryRepository.insertItem(item)
            val insertedItem = item.copy(id = id)
            shoppingListRepository.autoCheckAndAddPantryItem(insertedItem)
            engagementManager.recordItemAdded()
            val milestone = engagementManager.recordSuccessfulOperation()
            if (milestone != null) {
                _celebrateMilestone.value = milestone
            }
            _scannedItem.value = null
            _userMessage.value = getApplication<Application>().getString(com.example.R.string.msg_item_added, item.name)
        }
    }

    fun updatePantryItem(item: PantryItem) {
        viewModelScope.launch {
            pantryRepository.updateItem(item)
            shoppingListRepository.autoCheckAndAddPantryItem(item)
            _selectedItemForDetail.value = null
            _userMessage.value = getApplication<Application>().getString(com.example.R.string.msg_item_updated, item.name)
        }
    }

    fun markConsumed(item: PantryItem) {
        viewModelScope.launch {
            pantryRepository.markAsConsumed(item.id)
            shoppingListRepository.autoCheckAndAddPantryItem(item.copy(isConsumed = true))
            engagementManager.recordRescuedItem()
            val milestone = engagementManager.recordSuccessfulOperation()
            if (milestone != null) {
                _celebrateMilestone.value = milestone
            }
            _postOperationSavedItem.value = item.name
            if (_selectedItemForDetail.value?.id == item.id) {
                _selectedItemForDetail.value = null
            }
            _userMessage.value = getApplication<Application>().getString(com.example.R.string.msg_item_consumed, item.name)
        }
    }

    fun markWasted(item: PantryItem) {
        viewModelScope.launch {
            pantryRepository.markAsWasted(item.id)
            shoppingListRepository.autoCheckAndAddPantryItem(item.copy(isWasted = true))
            if (_selectedItemForDetail.value?.id == item.id) {
                _selectedItemForDetail.value = null
            }
            _userMessage.value = getApplication<Application>().getString(com.example.R.string.msg_item_wasted, item.name)
        }
    }

    fun addManualShoppingItem(name: String, brand: String = "", category: String = "Pantry", quantity: Double = 1.0, unit: String = "item") {
        viewModelScope.launch {
            shoppingListRepository.addManualItem(name, brand, category, quantity, unit)
        }
    }

    fun toggleShoppingItemPurchased(item: ShoppingListItem) {
        viewModelScope.launch {
            shoppingListRepository.setPurchased(item, !item.isPurchased)
        }
    }

    fun restockShoppingItemToPantry(shoppingItem: ShoppingListItem) {
        viewModelScope.launch {
            shoppingListRepository.setPurchased(shoppingItem, true)
            if (shoppingItem.pantryItemId != null) {
                val existing = rawActiveItems.value.find { it.id == shoppingItem.pantryItemId }
                if (existing != null) {
                    val updated = existing.copy(
                        quantity = existing.quantity + shoppingItem.quantityNeeded,
                        isConsumed = false,
                        isWasted = false
                    )
                    pantryRepository.updateItem(updated)
                } else {
                    val newItem = PantryItem(
                        name = shoppingItem.name,
                        brand = shoppingItem.brand,
                        category = shoppingItem.category,
                        quantity = shoppingItem.quantityNeeded,
                        unit = shoppingItem.unit
                    )
                    pantryRepository.insertItem(newItem)
                }
            } else {
                val newItem = PantryItem(
                    name = shoppingItem.name,
                    brand = shoppingItem.brand,
                    category = shoppingItem.category,
                    quantity = shoppingItem.quantityNeeded,
                    unit = shoppingItem.unit
                )
                pantryRepository.insertItem(newItem)
            }
            val milestone = engagementManager.recordSuccessfulOperation()
            if (milestone != null) {
                _celebrateMilestone.value = milestone
            }
            _userMessage.value = getApplication<Application>().getString(com.example.R.string.msg_shopping_item_restocked, shoppingItem.name)
        }
    }

    fun deleteShoppingListItem(id: Long) {
        viewModelScope.launch {
            shoppingListRepository.deleteItem(id)
        }
    }

    fun clearPurchasedShoppingItems() {
        viewModelScope.launch {
            shoppingListRepository.deletePurchasedItems()
        }
    }

    fun deleteItem(item: PantryItem) {
        viewModelScope.launch {
            pantryRepository.deleteItem(item.id)
            if (_selectedItemForDetail.value?.id == item.id) {
                _selectedItemForDetail.value = null
            }
            _userMessage.value = getApplication<Application>().getString(com.example.R.string.msg_item_removed, item.name)
        }
    }

    fun loadRescueRecipes() {
        val expiring = expiringSoonItems.value
        val itemsToUse = if (expiring.isNotEmpty()) expiring else rawActiveItems.value.take(3)
        if (itemsToUse.isEmpty()) {
            _matchedRecipes.value = emptyList()
            return
        }

        _isLoadingRecipes.value = true
        viewModelScope.launch {
            val recipes = foodApiRepository.fetchRecipesForExpiringItems(itemsToUse)
            _matchedRecipes.value = recipes
            _isLoadingRecipes.value = false
        }
    }
}
