package com.example.sufra.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class FoodRepository(context: Context) {
    private val file = File(context.filesDir, "items.json")
    private val wasteFile = File(context.filesDir, "waste.json")

    fun load(): List<FoodItem> {
        if (!file.exists()) return emptyList()
        return try {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                FoodItem(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    location = o.getString("location"),
                    shelfLifeDays = o.getInt("shelfLifeDays"),
                    purchasedAt = if (o.isNull("purchasedAt")) null else o.getLong("purchasedAt"),
                    photoPath = if (o.isNull("photoPath")) null else o.getString("photoPath"),
                    price = o.optDouble("price", 0.0),
                    needsRestock = o.optBoolean("needsRestock", false),
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(items: List<FoodItem>) {
        val arr = JSONArray()
        items.forEach {
            arr.put(
                JSONObject().apply {
                    put("id", it.id)
                    put("name", it.name)
                    put("location", it.location)
                    put("shelfLifeDays", it.shelfLifeDays)
                    put("purchasedAt", it.purchasedAt ?: JSONObject.NULL)
                    put("photoPath", it.photoPath ?: JSONObject.NULL)
                    put("price", it.price)
                    put("needsRestock", it.needsRestock)
                }
            )
        }
        file.writeText(arr.toString())
    }

    fun loadWaste(): List<WasteEvent> {
        if (!wasteFile.exists()) return emptyList()
        return try {
            val arr = JSONArray(wasteFile.readText())
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                WasteEvent(o.getString("name"), o.optDouble("price", 0.0), o.getLong("at"))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveWaste(list: List<WasteEvent>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().apply {
                put("name", it.name)
                put("price", it.price)
                put("at", it.at)
            })
        }
        wasteFile.writeText(arr.toString())
    }
}