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
import kotlin.math.abs

data class CategoryIconSpec(
    val icon: ImageVector,
    val color: Color,
    val emoji: String
)

object CategoryIconHelper {
    val PRESET_EMOJIS = listOf(
        "🥦" to "Vegetables",
        "🥬" to "Greens",
        "🥩" to "Meat",
        "🍗" to "Chicken",
        "🐟" to "Fish",
        "🦐" to "Seafood",
        "🌶️" to "Spices",
        "🧄" to "Garlic/Onion",
        "🍎" to "Fruits",
        "🍌" to "Banana",
        "🥛" to "Dairy/Milk",
        "🥚" to "Eggs",
        "🍞" to "Bakery/Bread",
        "🍚" to "Rice/Grains",
        "🥤" to "Beverages",
        "🍪" to "Snacks",
        "🧼" to "Household/Soap",
        "🚕" to "Transport",
        "💊" to "Medicine",
        "🌸" to "Flowers",
        "🐶" to "Pet Supplies",
        "🛒" to "General Market"
    )

    private val PRESET_COLORS = listOf(
        Color(0xFF2E7D32), Color(0xFFC62828), Color(0xFF0277BD),
        Color(0xFFEF6C00), Color(0xFF1565C0), Color(0xFF6D4C41),
        Color(0xFF8E24AA), Color(0xFFD81B60), Color(0xFF00897B),
        Color(0xFFF57F17), Color(0xFF43A047), Color(0xFF5E35B1)
    )

    fun getSpec(iconName: String): CategoryIconSpec {
        val cleanName = iconName.trim().lowercase()
        return when {
            cleanName == "vegetables" -> CategoryIconSpec(Icons.Default.ShoppingBag, Color(0xFF2E7D32), "🥦")
            cleanName == "meat" -> CategoryIconSpec(Icons.Default.Restaurant, Color(0xFFC62828), "🥩")
            cleanName == "fish" -> CategoryIconSpec(Icons.Default.SetMeal, Color(0xFF0277BD), "🐟")
            cleanName == "chicken" -> CategoryIconSpec(Icons.Default.Egg, Color(0xFFEF6C00), "🍗")
            cleanName == "transport" -> CategoryIconSpec(Icons.Default.DirectionsCar, Color(0xFF1565C0), "🚕")
            cleanName == "spices" -> CategoryIconSpec(Icons.Default.WaterDrop, Color(0xFF6D4C41), "🌶️")
            cleanName.startsWith("emoji:") -> {
                val emojiChar = cleanName.removePrefix("emoji:")
                val colorIdx = abs(emojiChar.hashCode()) % PRESET_COLORS.size
                CategoryIconSpec(Icons.Default.LocalGroceryStore, PRESET_COLORS[colorIdx], emojiChar)
            }
            cleanName.isNotEmpty() && isLikelyEmoji(cleanName) -> {
                val colorIdx = abs(cleanName.hashCode()) % PRESET_COLORS.size
                CategoryIconSpec(Icons.Default.LocalGroceryStore, PRESET_COLORS[colorIdx], cleanName)
            }
            else -> CategoryIconSpec(Icons.Default.LocalGroceryStore, Color(0xFF006A60), "🛒")
        }
    }

    private fun isLikelyEmoji(str: String): Boolean {
        if (str.isEmpty()) return false
        val codePoint = str.codePointAt(0)
        return codePoint in 0x1F300..0x1F9FF || codePoint in 0x2600..0x27BF || codePoint in 0x1F600..0x1F64F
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
