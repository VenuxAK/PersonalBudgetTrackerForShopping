package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.db.MarketDatabase
import com.example.data.repository.MarketRepository
import com.example.ui.screens.ActiveShoppingScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.TripDetailScreen
import com.example.ui.screens.TripSetupScreen
import com.example.ui.theme.MarketBudgetTheme
import com.example.ui.viewmodel.ActiveShoppingViewModel
import com.example.ui.viewmodel.DashboardViewModel

sealed class AppScreen {
    object Dashboard : AppScreen()
    object TripSetup : AppScreen()
    data class ActiveTrip(val tripId: Long) : AppScreen()
    data class TripDetail(val tripId: Long) : AppScreen()
}

class MainActivity : ComponentActivity() {

    private lateinit var repository: MarketRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Room Database & Repository
        val database = MarketDatabase.getDatabase(applicationContext)
        repository = MarketRepository(
            categoryDao = database.categoryDao(),
            itemDao = database.itemDao(),
            shoppingTripDao = database.shoppingTripDao(),
            tripItemDao = database.tripItemDao()
        )

        setContent {
            MarketBudgetTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MarketBudgetApp(repository = repository)
                }
            }
        }
    }
}

@Composable
fun MarketBudgetApp(repository: MarketRepository) {
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Dashboard) }

    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModel.Factory(repository)
    )

    Crossfade(targetState = currentScreen, label = "screenTransition") { screen ->
        when (screen) {
            is AppScreen.Dashboard -> {
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    onStartNewTrip = { currentScreen = AppScreen.TripSetup },
                    onResumeTrip = { tripId -> currentScreen = AppScreen.ActiveTrip(tripId) },
                    onViewTripDetails = { tripId -> currentScreen = AppScreen.TripDetail(tripId) }
                )
            }

            is AppScreen.TripSetup -> {
                TripSetupScreen(
                    onBack = { currentScreen = AppScreen.Dashboard },
                    onStartTrip = { budget, fare, transportLabel ->
                        dashboardViewModel.createTrip(budget, fare, transportLabel) { newTripId ->
                            currentScreen = AppScreen.ActiveTrip(newTripId)
                        }
                    }
                )
            }

            is AppScreen.ActiveTrip -> {
                val activeViewModel: ActiveShoppingViewModel = viewModel(
                    key = "active_trip_${screen.tripId}",
                    factory = ActiveShoppingViewModel.Factory(repository, screen.tripId)
                )

                ActiveShoppingScreen(
                    viewModel = activeViewModel,
                    onBack = { currentScreen = AppScreen.Dashboard },
                    onTripCompleted = {
                        currentScreen = AppScreen.TripDetail(screen.tripId)
                    }
                )
            }

            is AppScreen.TripDetail -> {
                val detailViewModel: ActiveShoppingViewModel = viewModel(
                    key = "detail_trip_${screen.tripId}",
                    factory = ActiveShoppingViewModel.Factory(repository, screen.tripId)
                )

                TripDetailScreen(
                    viewModel = detailViewModel,
                    onBack = { currentScreen = AppScreen.Dashboard }
                )
            }
        }
    }
}

