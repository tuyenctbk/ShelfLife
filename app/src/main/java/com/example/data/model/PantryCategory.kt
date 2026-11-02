package com.example.data.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Spa
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

enum class PantryCategory(
    val id: String,
    @StringRes val displayNameRes: Int,
    val lightContainerColor: Color,
    val lightContentColor: Color,
    val darkContainerColor: Color,
    val darkContentColor: Color
) {
    DAIRY(
        id = "Dairy",
        displayNameRes = R.string.category_dairy,
        lightContainerColor = Color(0xFFE0F2FE),
        lightContentColor = Color(0xFF0369A1),
        darkContainerColor = Color(0xFF082F49),
        darkContentColor = Color(0xFF7DD3FC)
    ),
    PRODUCE(
        id = "Produce",
        displayNameRes = R.string.category_produce,
        lightContainerColor = Color(0xFFDCFCE7),
        lightContentColor = Color(0xFF15803D),
        darkContainerColor = Color(0xFF052E16),
        darkContentColor = Color(0xFF86EFAC)
    ),
    GRAINS(
        id = "Grains",
        displayNameRes = R.string.category_grains,
        lightContainerColor = Color(0xFFFEF3C7),
        lightContentColor = Color(0xFFB45309),
        darkContainerColor = Color(0xFF451A03),
        darkContentColor = Color(0xFFFCD34D)
    ),
    MEAT(
        id = "Meat",
        displayNameRes = R.string.category_meat,
        lightContainerColor = Color(0xFFFFE4E6),
        lightContentColor = Color(0xFFBE123C),
        darkContainerColor = Color(0xFF4C0519),
        darkContentColor = Color(0xFFFDA4AF)
    ),
    PANTRY(
        id = "Pantry",
        displayNameRes = R.string.category_pantry,
        lightContainerColor = Color(0xFFFFEDD5),
        lightContentColor = Color(0xFFC2410C),
        darkContainerColor = Color(0xFF431407),
        darkContentColor = Color(0xFFFDBA74)
    ),
    FROZEN(
        id = "Frozen",
        displayNameRes = R.string.category_frozen,
        lightContainerColor = Color(0xFFE0F7FA),
        lightContentColor = Color(0xFF00838F),
        darkContainerColor = Color(0xFF00363A),
        darkContentColor = Color(0xFF80DEEA)
    ),
    SNACKS(
        id = "Snacks",
        displayNameRes = R.string.category_snacks,
        lightContainerColor = Color(0xFFF3E8FF),
        lightContentColor = Color(0xFF7E22CE),
        darkContainerColor = Color(0xFF3B0764),
        darkContentColor = Color(0xFFD8B4FE)
    ),
    BEVERAGES(
        id = "Beverages",
        displayNameRes = R.string.category_beverages,
        lightContainerColor = Color(0xFFEDE9FE),
        lightContentColor = Color(0xFF5B21B6),
        darkContainerColor = Color(0xFF2E1065),
        darkContentColor = Color(0xFFC4B5FD)
    ),
    OTHER(
        id = "Other",
        displayNameRes = R.string.category_other,
        lightContainerColor = Color(0xFFF1F5F9),
        lightContentColor = Color(0xFF475569),
        darkContainerColor = Color(0xFF1E293B),
        darkContentColor = Color(0xFFCBD5E1)
    );

    fun getIcon(): ImageVector = when (this) {
        DAIRY -> Icons.Default.Egg
        PRODUCE -> Icons.Default.Spa
        GRAINS -> Icons.Default.Grain
        MEAT -> Icons.Default.Restaurant
        PANTRY -> Icons.Default.Kitchen
        FROZEN -> Icons.Default.AcUnit
        SNACKS -> Icons.Default.Fastfood
        BEVERAGES -> Icons.Default.LocalDrink
        OTHER -> Icons.Default.Category
    }

    companion object {
        fun fromString(value: String?): PantryCategory {
            if (value.isNullOrBlank()) return OTHER
            val trimmed = value.trim()
            entries.firstOrNull { it.name.equals(trimmed, ignoreCase = true) || it.id.equals(trimmed, ignoreCase = true) }?.let { return it }

            val lower = trimmed.lowercase()
            return when {
                lower.contains("dairy") || lower.contains("milk") || lower.contains("cheese") || lower.contains("yogurt") || lower.contains("butter") || lower.contains("cream") -> DAIRY
                lower.contains("produce") || lower.contains("fruit") || lower.contains("vegetable") || lower.contains("salad") || lower.contains("herb") || lower.contains("spinach") || lower.contains("apple") -> PRODUCE
                lower.contains("grain") || lower.contains("pasta") || lower.contains("rice") || lower.contains("cereal") || lower.contains("bread") || lower.contains("bakery") || lower.contains("oat") || lower.contains("flour") || lower.contains("noodle") || lower.contains("penne") || lower.contains("quinoa") -> GRAINS
                lower.contains("meat") || lower.contains("poultry") || lower.contains("beef") || lower.contains("chicken") || lower.contains("pork") || lower.contains("fish") || lower.contains("seafood") || lower.contains("egg") -> MEAT
                lower.contains("frozen") || lower.contains("ice cream") -> FROZEN
                lower.contains("snack") || lower.contains("cookie") || lower.contains("chip") || lower.contains("cracker") || lower.contains("candy") || lower.contains("chocolate") -> SNACKS
                lower.contains("beverage") || lower.contains("drink") || lower.contains("juice") || lower.contains("soda") || lower.contains("coffee") || lower.contains("tea") || lower.contains("cola") -> BEVERAGES
                lower.contains("pantry") || lower.contains("canned") || lower.contains("sauce") || lower.contains("spice") || lower.contains("oil") || lower.contains("soup") -> PANTRY
                else -> OTHER
            }
        }
    }
}
