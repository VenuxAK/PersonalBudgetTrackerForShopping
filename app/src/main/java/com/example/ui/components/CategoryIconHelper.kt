package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SetMeal
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.util.AppLanguage
import com.example.util.LanguageState

data class CategoryIconSpec(
    val icon: ImageVector,
    val color: Color,
    val emoji: String
)

object CategoryIconHelper {
    fun getSpec(iconName: String): CategoryIconSpec {
        return when (iconName.lowercase()) {
            "vegetables" -> CategoryIconSpec(
                icon = Icons.Default.ShoppingBag,
                color = Color(0xFF2E7D32),
                emoji = "🥬"
            )
            "meat" -> CategoryIconSpec(
                icon = Icons.Default.Restaurant,
                color = Color(0xFFC62828),
                emoji = "🥩"
            )
            "fish" -> CategoryIconSpec(
                icon = Icons.Default.SetMeal,
                color = Color(0xFF0277BD),
                emoji = "🐟"
            )
            "chicken" -> CategoryIconSpec(
                icon = Icons.Default.Egg,
                color = Color(0xFFEF6C00),
                emoji = "🍗"
            )
            "transport" -> CategoryIconSpec(
                icon = Icons.Default.DirectionsCar,
                color = Color(0xFF1565C0),
                emoji = "🚕"
            )
            "spices" -> CategoryIconSpec(
                icon = Icons.Default.WaterDrop,
                color = Color(0xFF6D4C41),
                emoji = "🌶️"
            )
            else -> CategoryIconSpec(
                icon = Icons.Default.LocalGroceryStore,
                color = Color(0xFF006A60),
                emoji = "🛒"
            )
        }
    }

    fun getDisplayName(categoryName: String, lang: AppLanguage = LanguageState.currentLanguage): String {
        if (lang == AppLanguage.ENGLISH) return categoryName
        return when (categoryName.lowercase()) {
            "vegetables" -> "ဟင်းသီးဟင်းရွက်"
            "meat" -> "အသား"
            "fish" -> "ငါး"
            "chicken" -> "ကြက်သား"
            "transport" -> "လမ်းစရိတ်/စက်သုံးဆီ"
            "spices" -> "ဟင်းခတ်အမွှေးအကြိုင်"
            else -> categoryName
        }
    }
}

