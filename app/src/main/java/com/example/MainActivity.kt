package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import com.example.data.db.MarketDatabase
import com.example.data.repository.MarketRepository
import com.example.ui.screens.ActiveShoppingScreen
import com.example.ui.screens.CategoriesManagementScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ItemsManagementScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TripDetailScreen
import com.example.ui.screens.TripSetupScreen
import com.example.ui.theme.MarketBudgetTheme
import com.example.ui.viewmodel.ActiveShoppingViewModel
import com.example.ui.viewmodel.DashboardViewModel
import com.example.ui.viewmodel.ManagementViewModel
import com.example.util.currentStrings

sealed class AppScreen {
    object Dashboard : AppScreen()
    object TripSetup : AppScreen()
    data class ActiveTrip(val tripId: Long) : AppScreen()
    data class TripDetail(val tripId: Long) : AppScreen()
    object ItemsManagement : AppScreen()
    object CategoriesManagement : AppScreen()
}

enum class BottomNavTab(val icon: ImageVector, val tag: String) {
    Market(Icons.Default.ShoppingCart, "nav_market_tab"),
    Items(Icons.Default.Inventory, "nav_items_tab"),
    Categories(Icons.Default.Category, "nav_categories_tab")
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
    var isSplashVisible by remember { mutableStateOf(true) }
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Dashboard) }
    var selectedTab by remember { mutableStateOf(BottomNavTab.Market) }
    var isSwitchingPage by remember { mutableStateOf(false) }
    val strings = currentStrings

    if (isSplashVisible) {
        SplashScreen(
            onSplashFinished = { isSplashVisible = false }
        )
    } else {
        LaunchedEffect(currentScreen) {
            isSwitchingPage = true
            delay(300)
            isSwitchingPage = false
        }

        val dashboardViewModel: DashboardViewModel = viewModel(
            factory = DashboardViewModel.Factory(repository)
        )

        val managementViewModel: ManagementViewModel = viewModel(
            factory = ManagementViewModel.Factory(repository)
        )

        Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                val tabs = listOf(
                    BottomNavTab.Market to strings.navMarket,
                    BottomNavTab.Items to strings.navItems,
                    BottomNavTab.Categories to strings.navCategories
                )

                tabs.forEach { (tab, labelStr) ->
                    val isSelected = when (tab) {
                        BottomNavTab.Market -> currentScreen is AppScreen.Dashboard || currentScreen is AppScreen.TripSetup || currentScreen is AppScreen.ActiveTrip || currentScreen is AppScreen.TripDetail
                        BottomNavTab.Items -> currentScreen is AppScreen.ItemsManagement
                        BottomNavTab.Categories -> currentScreen is AppScreen.CategoriesManagement
                    }

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            selectedTab = tab
                            currentScreen = when (tab) {
                                BottomNavTab.Market -> AppScreen.Dashboard
                                BottomNavTab.Items -> AppScreen.ItemsManagement
                                BottomNavTab.Categories -> AppScreen.CategoriesManagement
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = labelStr) },
                        label = { Text(labelStr, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        modifier = Modifier.testTag(tab.tag)
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                },
                label = "screenAnimatedTransition"
            ) { screen ->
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

                    is AppScreen.ItemsManagement -> {
                        ItemsManagementScreen(viewModel = managementViewModel)
                    }

                    is AppScreen.CategoriesManagement -> {
                        CategoriesManagementScreen(viewModel = managementViewModel)
                    }
                }
            }

            if (isSwitchingPage) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer
                )
            }
        }
    }
}
}
