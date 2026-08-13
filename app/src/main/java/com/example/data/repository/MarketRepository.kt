package com.example.data.repository

import com.example.data.dao.CategoryDao
import com.example.data.dao.ItemDao
import com.example.data.dao.ShoppingTripDao
import com.example.data.dao.TripItemDao
import com.example.data.entity.CategoryEntity
import com.example.data.entity.ItemEntity
import com.example.data.entity.ShoppingTripEntity
import com.example.data.entity.TripItemEntity
import com.example.data.model.TripItemWithDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class MarketRepository(
    private val categoryDao: CategoryDao,
    private val itemDao: ItemDao,
    private val shoppingTripDao: ShoppingTripDao,
    private val tripItemDao: TripItemDao
) {
    val allCategories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()
    val allTrips: Flow<List<ShoppingTripEntity>> = shoppingTripDao.getAllTrips()
    val activeTrip: Flow<ShoppingTripEntity?> = shoppingTripDao.getActiveTrip()

    suspend fun ensureDefaultCategories() {
        val existing = categoryDao.getAllCategories().firstOrNull()
        if (existing.isNullOrEmpty()) {
            val defaultCategories = listOf(
                CategoryEntity(name = "Vegetables", iconName = "vegetables"),
                CategoryEntity(name = "Meat", iconName = "meat"),
                CategoryEntity(name = "Fish", iconName = "fish"),
                CategoryEntity(name = "Chicken", iconName = "chicken"),
                CategoryEntity(name = "Transport", iconName = "transport"),
                CategoryEntity(name = "Spices", iconName = "spices")
            )
            categoryDao.insertCategories(defaultCategories)
        }
    }

    fun searchItems(query: String): Flow<List<ItemEntity>> {
        return if (query.isBlank()) {
            itemDao.getAllItems()
        } else {
            itemDao.searchItemsByName(query)
        }
    }

    fun getTripById(tripId: Long): Flow<ShoppingTripEntity?> {
        return shoppingTripDao.getTripById(tripId)
    }

    fun getTripItems(tripId: Long): Flow<List<TripItemWithDetails>> {
        return tripItemDao.getTripItemsWithDetails(tripId)
    }

    suspend fun createShoppingTrip(
        totalBudget: Double,
        initialTransportFare: Double = 0.0,
        transportItemName: String = "Transport / Fuel"
    ): Long {
        ensureDefaultCategories()
        val newTrip = ShoppingTripEntity(
            totalBudget = totalBudget,
            currentSpent = 0.0,
            isCompleted = false
        )
        val tripId = shoppingTripDao.insertTrip(newTrip)

        if (initialTransportFare > 0.0) {
            val transportCategory = categoryDao.getCategoryByName("Transport")
                ?: categoryDao.getAllCategories().firstOrNull()?.firstOrNull()
            
            if (transportCategory != null) {
                addItemToTrip(
                    tripId = tripId,
                    itemName = transportItemName,
                    categoryId = transportCategory.id,
                    price = initialTransportFare,
                    quantity = 1.0
                )
            }
        }
        return tripId
    }

    suspend fun addItemToTrip(
        tripId: Long,
        itemName: String,
        categoryId: Long,
        price: Double,
        quantity: Double = 1.0,
        unit: String = "ပိဿာ"
    ) {
        val trimmedName = itemName.trim()
        if (trimmedName.isEmpty()) return

        // 1. Check or create Item in Master Table
        var item = itemDao.getItemByNameExact(trimmedName)
        val itemId = if (item == null) {
            val newItem = ItemEntity(
                name = trimmedName,
                categoryId = categoryId,
                lastKnownPrice = price,
                unit = unit
            )
            itemDao.insertItem(newItem)
        } else {
            itemDao.updateLastKnownPrice(item.id, price)
            item.id
        }

        // 2. Add Trip Item entry
        val tripItem = TripItemEntity(
            tripId = tripId,
            itemId = itemId,
            actualPricePaid = price,
            quantity = quantity,
            unit = unit
        )
        tripItemDao.insertTripItem(tripItem)

        // 3. Update total currentSpent for the trip
        updateTripTotalSpent(tripId)
    }

    suspend fun removeTripItem(tripItemId: Long, tripId: Long) {
        tripItemDao.deleteTripItemById(tripItemId)
        updateTripTotalSpent(tripId)
    }

    private suspend fun updateTripTotalSpent(tripId: Long) {
        val newTotal = tripItemDao.calculateTripTotal(tripId) ?: 0.0
        shoppingTripDao.updateTripSpent(tripId, newTotal)
    }

    suspend fun completeTrip(tripId: Long) {
        shoppingTripDao.markTripCompleted(tripId)
    }

    suspend fun deleteTrip(tripId: Long) {
        shoppingTripDao.deleteTrip(tripId)
    }

    // --- Master Item Management ---
    val allMasterItems: Flow<List<ItemEntity>> = itemDao.getAllItems()

    suspend fun saveMasterItem(name: String, categoryId: Long, price: Double, unit: String = "ပိဿာ", existingId: Long = 0) {
        if (existingId > 0) {
            itemDao.updateItem(ItemEntity(id = existingId, name = name.trim(), categoryId = categoryId, lastKnownPrice = price, unit = unit))
        } else {
            itemDao.insertItem(ItemEntity(name = name.trim(), categoryId = categoryId, lastKnownPrice = price, unit = unit))
        }
    }

    suspend fun deleteMasterItem(id: Long) {
        itemDao.deleteItemById(id)
    }

    // --- Category Management ---
    suspend fun saveCategory(name: String, iconName: String, existingId: Long = 0) {
        if (existingId > 0) {
            categoryDao.updateCategory(CategoryEntity(id = existingId, name = name.trim(), iconName = iconName))
        } else {
            categoryDao.insertCategory(CategoryEntity(name = name.trim(), iconName = iconName))
        }
    }

    suspend fun deleteCategory(id: Long) {
        categoryDao.deleteCategoryById(id)
    }
}
