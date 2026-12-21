package com.example.sufra.data

import java.util.concurrent.TimeUnit

val LOCATIONS = listOf("ثلاجة", "فريزر", "مخزن")

data class FoodItem(
    val id: String,
    val name: String,
    val location: String,
    val shelfLifeDays: Int,
    val purchasedAt: Long? = null,
    val photoPath: String? = null,
    val price: Double = 0.0,
    val needsRestock: Boolean = false, // خلص: يظهر في قائمة التسوق
) {
    fun daysLeft(now: Long = System.currentTimeMillis()): Int? {
        val bought = purchasedAt ?: return null
        val elapsed = TimeUnit.MILLISECONDS.toDays(now - bought).toInt()
        return shelfLifeDays - elapsed
    }
}

data class WasteEvent(val name: String, val price: Double, val at: Long)