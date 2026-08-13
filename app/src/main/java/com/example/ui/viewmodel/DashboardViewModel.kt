package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.entity.ShoppingTripEntity
import com.example.data.repository.MarketRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val trips: List<ShoppingTripEntity> = emptyList(),
    val activeTrip: ShoppingTripEntity? = null,
    val totalSpentThisMonth: Double = 0.0,
    val totalTripsThisMonth: Int = 0,
    val averageBudgetAdherencePercent: Int = 100,
    val isLoading: Boolean = true
)

class DashboardViewModel(
    private val repository: MarketRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.ensureDefaultCategories()
        }
    }

    val activeTrip: StateFlow<ShoppingTripEntity?> = repository.activeTrip
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val uiState: StateFlow<DashboardUiState> = repository.allTrips
        .map { trips ->
            val completedTrips = trips.filter { it.isCompleted }
            val active = trips.find { !it.isCompleted }

            val totalSpentMonth = trips.sumOf { it.currentSpent }
            val countMonth = trips.size

            val adherenceList = completedTrips.map { trip ->
                if (trip.totalBudget > 0) {
                    ((trip.currentSpent / trip.totalBudget) * 100).coerceAtMost(200.0)
                } else 100.0
            }
            val avgAdherence = if (adherenceList.isNotEmpty()) {
                adherenceList.average().toInt()
            } else 100

            DashboardUiState(
                trips = trips,
                activeTrip = active,
                totalSpentThisMonth = totalSpentMonth,
                totalTripsThisMonth = countMonth,
                averageBudgetAdherencePercent = avgAdherence,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DashboardUiState()
        )

    fun createTrip(
        budget: Double,
        transportFare: Double,
        transportLabel: String = "Transport / Fuel",
        onTripCreated: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val tripId = repository.createShoppingTrip(budget, transportFare, transportLabel)
            onTripCreated(tripId)
        }
    }

    fun deleteTrip(tripId: Long) {
        viewModelScope.launch {
            repository.deleteTrip(tripId)
        }
    }

    class Factory(
        private val repository: MarketRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(repository) as T
        }
    }
}
