package com.example.sufra.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.sufra.FoodViewModel

@Composable
fun AppRoot(vm: FoodViewModel) {
    val items by vm.items.collectAsState()
    val waste by vm.waste.collectAsState()
    var tab by rememberSaveable { mutableStateOf("HOME") }
    var adding by rememberSaveable { mutableStateOf(false) }
    var showAlerts by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = adding || showAlerts) {
        adding = false
        showAlerts = false
    }
    BackHandler(enabled = !adding && !showAlerts && tab != "HOME") { tab = "HOME" }

    when {
        adding -> AddItemScreen(
            onSave = { name, loc, days, photo, bought, price ->
                vm.add(name, loc, days, photo, bought, price)
                adding = false
            },
            onBack = { adding = false },
        )

        showAlerts -> AlertsScreen(items, onBack = { showAlerts = false })

        else -> {
            val navColors = NavigationBarItemDefaults.colors(
                indicatorColor = Color(0xFFDCEBDD),
                selectedIconColor = GreenDark,
                selectedTextColor = GreenDark,
            )
            val restockCount = items.count { it.needsRestock }

            Scaffold(
                containerColor = Cream,
                floatingActionButton = {
                    if (tab == "HOME") {
                        FloatingActionButton(
                            onClick = { adding = true },
                            containerColor = Orange,
                            contentColor = Color.White,
                            shape = CircleShape,
                        ) { Icon(Icons.Default.Add, contentDescription = "إضافة منتج") }
                    }
                },
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        NavigationBarItem(
                            selected = tab == "HOME", onClick = { tab = "HOME" },
                            icon = { Icon(Icons.Default.Home, null) },
                            label = { Text("الرئيسية") }, colors = navColors,
                        )
                        NavigationBarItem(
                            selected = tab == "RECIPES", onClick = { tab = "RECIPES" },
                            icon = { Icon(Icons.AutoMirrored.Filled.List, null) },
                            label = { Text("وصفات") }, colors = navColors,
                        )
                        NavigationBarItem(
                            selected = tab == "SHOPPING", onClick = { tab = "SHOPPING" },
                            icon = {
                                BadgedBox(badge = {
                                    if (restockCount > 0) Badge { Text("$restockCount") }
                                }) { Icon(Icons.Default.ShoppingCart, null) }
                            },
                            label = { Text("التسوق") }, colors = navColors,
                        )
                        NavigationBarItem(
                            selected = tab == "SAVINGS", onClick = { tab = "SAVINGS" },
                            icon = { Icon(Icons.Default.Star, null) },
                            label = { Text("التوفير") }, colors = navColors,
                        )
                    }
                },
            ) { padding ->
                val m = Modifier.padding(padding)
                when (tab) {
                    "RECIPES" -> RecipesScreen(items, m)
                    "SHOPPING" -> ShoppingScreen(items, onBought = vm::markPurchased, modifier = m)
                    "SAVINGS" -> SavingsScreen(items, waste, m)
                    else -> HomeContent(
                        items = items,
                        onBell = { showAlerts = true },
                        onBought = vm::markPurchased,
                        onMarkOut = vm::markOut,
                        onDiscard = vm::discard,
                        onDelete = vm::delete,
                        modifier = m,
                    )
                }
            }
        }
    }
}