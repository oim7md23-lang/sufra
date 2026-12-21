package com.example.sufra

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.sufra.data.FoodItem
import com.example.sufra.data.FoodRepository
import com.example.sufra.data.WasteEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.UUID

class FoodViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = FoodRepository(app)
    private val _items = MutableStateFlow(repo.load())
    val items: StateFlow<List<FoodItem>> = _items.asStateFlow()
    private val _waste = MutableStateFlow(repo.loadWaste())
    val waste: StateFlow<List<WasteEvent>> = _waste.asStateFlow()

    private fun update(newList: List<FoodItem>) {
        _items.value = newList
        repo.save(newList)
    }

    fun add(
        name: String, location: String, shelfLifeDays: Int,
        photoPath: String?, boughtNow: Boolean, price: Double,
    ) {
        val item = FoodItem(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            location = location,
            shelfLifeDays = shelfLifeDays,
            purchasedAt = if (boughtNow) System.currentTimeMillis() else null,
            photoPath = photoPath,
            price = price,
        )
        update(_items.value + item)
    }

    /** اشتريته: يبدأ العد من الآن ويخرج من قائمة التسوق. */
    fun markPurchased(id: String) {
        val now = System.currentTimeMillis()
        update(_items.value.map {
            if (it.id == id) it.copy(purchasedAt = now, needsRestock = false) else it
        })
    }

    /** خلص: ينتقل لقائمة التسوق. */
    fun markOut(id: String) {
        update(_items.value.map { if (it.id == id) it.copy(needsRestock = true) else it })
    }

    /** فسد ورميته: يُسجَّل في الهدر ثم ينتقل لقائمة التسوق. */
    fun discard(id: String) {
        val item = _items.value.firstOrNull { it.id == id } ?: return
        val w = _waste.value + WasteEvent(item.name, item.price, System.currentTimeMillis())
        _waste.value = w
        repo.saveWaste(w)
        markOut(id)
    }

    fun delete(id: String) {
        _items.value.firstOrNull { it.id == id }?.photoPath?.let { File(it).delete() }
        update(_items.value.filterNot { it.id == id })
    }
}