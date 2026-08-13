package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.entity.CategoryEntity
import com.example.data.entity.ItemEntity
import com.example.data.entity.ShoppingTripEntity
import com.example.data.model.TripItemWithDetails
import com.example.data.repository.MarketRepository
import com.example.ui.components.CategoryIconHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveShoppingUiState(
    val trip: ShoppingTripEntity? = null,
    val tripItems: List<TripItemWithDetails> = emptyList(),
    val itemsByCategory: Map<CategoryEntity, List<TripItemWithDetails>> = emptyMap(),
    val categories: List<CategoryEntity> = emptyList(),
    val totalBudget: Double = 0.0,
    val currentSpent: Double = 0.0,
    val remainingBudget: Double = 0.0,
    val budgetProgress: Float = 0f,
    val isNearLimit: Boolean = false,
    val isOverBudget: Boolean = false,
    val isLoading: Boolean = true,
    val isActionLoading: Boolean = false
)

class ActiveShoppingViewModel(
    private val repository: MarketRepository,
    private val tripId: Long
) : ViewModel() {

    // Input state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<CategoryEntity?>(null)
    val selectedCategory: StateFlow<CategoryEntity?> = _selectedCategory.asStateFlow()

    private val _enteredPrice = MutableStateFlow("")
    val enteredPrice: StateFlow<String> = _enteredPrice.asStateFlow()

    private val _enteredQuantity = MutableStateFlow("1")
    val enteredQuantity: StateFlow<String> = _enteredQuantity.asStateFlow()

    private val _selectedUnit = MutableStateFlow("none")
    val selectedUnit: StateFlow<String> = _selectedUnit.asStateFlow()

    private val _selectedSuggestion = MutableStateFlow<ItemEntity?>(null)
    val selectedSuggestion: StateFlow<ItemEntity?> = _selectedSuggestion.asStateFlow()

    private val _isActionLoading = MutableStateFlow(false)
    val isActionLoading: StateFlow<Boolean> = _isActionLoading.asStateFlow()

    // Auto suggestions matching query
    @OptIn(ExperimentalCoroutinesApi::class)
    val autoSuggestions: StateFlow<List<ItemEntity>> = _searchQuery
        .flatMapLatest { query ->
            if (query.trim().isEmpty()) flowOf(emptyList())
            else repository.searchItems(query.trim())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val categories: StateFlow<List<CategoryEntity>> = repository.allCategories
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val uiState: StateFlow<ActiveShoppingUiState> = combine(
        repository.getTripById(tripId),
        repository.getTripItems(tripId),
        repository.allCategories,
        _isActionLoading
    ) { trip, items, cats, actionLoading ->
        if (trip == null) {
            ActiveShoppingUiState(isLoading = false)
        } else {
            val spent = trip.currentSpent
            val budget = trip.totalBudget
            val remaining = budget - spent
            val progress = if (budget > 0) (spent / budget).toFloat().coerceIn(0f, 2f) else 0f
            val isOver = remaining <= 0 && spent > 0
            val isNear = progress >= 0.70f && !isOver

            // Group items by category
            val grouped = items.groupBy { it.category }

            // Default initial category if none selected
            if (_selectedCategory.value == null && cats.isNotEmpty()) {
                _selectedCategory.value = cats.first()
            }

            ActiveShoppingUiState(
                trip = trip,
                tripItems = items,
                itemsByCategory = grouped,
                categories = cats,
                totalBudget = budget,
                currentSpent = spent,
                remainingBudget = remaining,
                budgetProgress = progress,
                isNearLimit = isNear,
                isOverBudget = isOver,
                isLoading = false,
                isActionLoading = actionLoading
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ActiveShoppingUiState()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        _selectedSuggestion.value = null
    }

    fun onSelectSuggestion(item: ItemEntity) {
        _selectedSuggestion.value = item
        _searchQuery.value = item.name
        _enteredPrice.value = if (item.lastKnownPrice > 0) item.lastKnownPrice.toString() else ""
        _selectedUnit.value = item.unit.ifEmpty { "ပိဿာ" }
        
        // Auto select category matching suggestion
        val currentCats = categories.value
        val catMatch = currentCats.find { it.id == item.categoryId }
        if (catMatch != null) {
            _selectedCategory.value = catMatch
        }
    }

    fun onCategorySelect(category: CategoryEntity) {
        _selectedCategory.value = category
    }

    fun onPriceChange(price: String) {
        _enteredPrice.value = price
    }

    fun onQuantityChange(qty: String) {
        _enteredQuantity.value = qty
    }

    fun onUnitChange(unit: String) {
        _selectedUnit.value = unit
    }

    fun addItem() {
        val rawName = _searchQuery.value.trim()
        val cat = _selectedCategory.value ?: categories.value.firstOrNull() ?: return
        val localizedCatName = CategoryIconHelper.getDisplayName(cat.name)
        val name = if (rawName.isNotEmpty()) rawName else localizedCatName
        val price = _enteredPrice.value.toDoubleOrNull() ?: 0.0
        val qty = _enteredQuantity.value.toDoubleOrNull() ?: 1.0
        val unit = _selectedUnit.value

        if (price <= 0) return

        viewModelScope.launch {
            _isActionLoading.value = true
            repository.addItemToTrip(
                tripId = tripId,
                itemName = name,
                categoryId = cat.id,
                price = price,
                quantity = qty,
                unit = unit
            )

            // Reset inputs
            _searchQuery.value = ""
            _enteredPrice.value = ""
            _enteredQuantity.value = "1"
            _selectedSuggestion.value = null
            delay(150)
            _isActionLoading.value = false
        }
    }

    fun removeItem(tripItemId: Long) {
        viewModelScope.launch {
            _isActionLoading.value = true
            repository.removeTripItem(tripItemId, tripId)
            delay(150)
            _isActionLoading.value = false
        }
    }

    fun completeTrip(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isActionLoading.value = true
            repository.completeTrip(tripId)
            delay(200)
            _isActionLoading.value = false
            onSuccess()
        }
    }

    class Factory(
        private val repository: MarketRepository,
        private val tripId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ActiveShoppingViewModel(repository, tripId) as T
        }
    }
}
