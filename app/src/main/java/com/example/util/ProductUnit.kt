package com.example.util

enum class ProductUnit(
    val code: String,
    val myanmarLabel: String,
    val englishLabel: String
) {
    NONE("none", "မလိုပါ", "None"),
    VISS("viss", "ပိဿာ", "Viss"),
    TIKAL("tikal", "ကျပ်သား", "Kyat-tha"),
    PCS("pcs", "ခု", "Pcs"),
    PACK("pack", "ထုပ်", "Pack"),
    KG("kg", "ကီလို", "Kg"),
    GRAM("g", "ဂရမ်", "Gram"),
    LITER("liter", "လီတာ", "Liter"),
    BOX("box", "ဘူး", "Box"),
    BUNDLE("bundle", "စည်း", "Bundle"),
    SACK("sack", "အိတ်", "Sack");

    companion object {
        val ALL_UNITS = values().toList()

        fun isNoUnit(unitStr: String?): Boolean {
            if (unitStr == null || unitStr.isBlank()) return true
            return unitStr.equals("none", ignoreCase = true) ||
                   unitStr.equals("မလိုပါ", ignoreCase = true) ||
                   unitStr.equals("None", ignoreCase = true) ||
                   unitStr.equals("N/A", ignoreCase = true)
        }

        fun getDisplayName(unitStr: String, lang: AppLanguage = LanguageState.currentLanguage): String {
            if (isNoUnit(unitStr)) return ""
            val matching = ALL_UNITS.find { 
                it.code.equals(unitStr, ignoreCase = true) || 
                it.myanmarLabel.equals(unitStr, ignoreCase = true) || 
                it.englishLabel.equals(unitStr, ignoreCase = true)
            }
            return if (matching != null) {
                if (lang == AppLanguage.BURMESE) matching.myanmarLabel else matching.englishLabel
            } else {
                unitStr
            }
        }

        fun formatQuantityWithUnit(quantity: Double, unitStr: String, lang: AppLanguage = LanguageState.currentLanguage): String {
            if (isNoUnit(unitStr)) {
                return if (quantity > 1.0) "x${if (quantity % 1.0 == 0.0) quantity.toInt() else quantity}" else ""
            }
            val formattedQty = if (quantity % 1.0 == 0.0) {
                quantity.toInt().toString()
            } else {
                String.format("%.2f", quantity)
            }
            val unitDisplay = getDisplayName(unitStr, lang)
            return "$formattedQty $unitDisplay"
        }
    }
}
