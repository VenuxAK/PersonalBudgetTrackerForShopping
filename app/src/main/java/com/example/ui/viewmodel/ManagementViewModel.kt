package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.entity.CategoryEntity
import com.example.data.entity.ItemEntity
import com.example.data.repository.MarketRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ManagementUiState(
    val items: List<ItemEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryFilter: Long? = null,
    val isLoading: Boolean = false
)

class ManagementViewModel(
    private val repository: MarketRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategoryFilter = MutableStateFlow<Long?>(null)
    val selectedCategoryFilter: StateFlow<Long?> = _selectedCategoryFilter

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    val categories: StateFlow<List<CategoryEntity>> = repository.allCategories
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val uiState: StateFlow<ManagementUiState> = combine(
        repository.allMasterItems,
        repository.allCategories,
        _searchQuery,
        _selectedCategoryFilter,
        _isLoading
    ) { items, categories, query, catFilter, loading ->
        val filteredItems = items.filter { item ->
            val matchesQuery = query.isBlank() || item.name.contains(query, ignoreCase = true)
            val matchesCategory = catFilter == null || item.categoryId == catFilter
            matchesQuery && matchesCategory
        }
        ManagementUiState(
            items = filteredItems,
            categories = categories,
            searchQuery = query,
            selectedCategoryFilter = catFilter,
            isLoading = loading
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ManagementUiState()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategoryFilterSelect(categoryId: Long?) {
        _selectedCategoryFilter.value = if (_selectedCategoryFilter.value == categoryId) null else categoryId
    }

    fun saveItem(name: String, categoryId: Long, price: Double, unit: String = "ပိဿာ", id: Long = 0, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.saveMasterItem(name, categoryId, price, unit, id)
            delay(200) // smooth loading cue
            _isLoading.value = false
            onComplete()
        }
    }

    fun deleteItem(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.deleteMasterItem(id)
            delay(150)
            _isLoading.value = false
        }
    }

    fun saveCategory(name: String, iconName: String, id: Long = 0, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.saveCategory(name, iconName, id)
            delay(200)
            _isLoading.value = false
            onComplete()
        }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.deleteCategory(id)
            delay(150)
            _isLoading.value = false
        }
    }

    class Factory(private val repository: MarketRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ManagementViewModel(repository) as T
        }
    }
}
