package com.example.sufra.ui

import androidx.compose.ui.graphics.Color
import com.example.sufra.data.FoodItem

data class Status(val text: String, val color: Color)

fun arDays(n: Int): String = when {
    n == 1 -> "يوم"
    n == 2 -> "يومين"
    n in 3..10 -> "$n أيام"
    else -> "$n يوماً"
}

fun statusOf(item: FoodItem): Status {
    if (item.needsRestock) return Status("خلص", Color(0xFF8A938D))
    val d = item.daysLeft() ?: return Status("لم يُشترَ بعد", Color(0xFF8A938D))
    return when {
        d < 0 -> Status("منتهٍ منذ ${arDays(-d)}", Color(0xFFB42318))
        d == 0 -> Status("ينتهي اليوم", Color(0xFFC2571A))
        d == 1 -> Status("ينتهي غداً", Color(0xFFC2571A))
        d <= 5 -> Status("بعد ${arDays(d)}", Color(0xFFB7791F))
        else -> Status("بعد ${arDays(d)}", Color(0xFF2F7D55))
    }
}

/** أغراض منتهية أو تنتهي خلال يومين (للتنبيهات). */
fun alertItems(items: List<FoodItem>): List<FoodItem> =
    items.filter { !it.needsRestock && (it.daysLeft() ?: Int.MAX_VALUE) <= 2 }
        .sortedBy { it.daysLeft() }