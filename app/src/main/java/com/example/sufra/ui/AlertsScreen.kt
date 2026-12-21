package com.example.sufra.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sufra.data.FoodItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(items: List<FoodItem>, onBack: () -> Unit) {
    val list = alertItems(items)
    Scaffold(
        containerColor = Cream,
        topBar = {
            TopAppBar(
                title = { Text("التنبيهات", fontWeight = FontWeight.ExtraBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "رجوع") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Cream),
            )
        },
    ) { padding ->
        if (list.isEmpty()) {
            EmptyHint("لا توجد تنبيهات الآن.\nكل أغراضك بحالة جيدة.", Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(list, key = { it.id }) { item ->
                    val s = statusOf(item)
                    val expired = (item.daysLeft() ?: 0) < 0
                    InfoCard {
                        Text(item.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).background(s.color, CircleShape))
                            Spacer(Modifier.width(6.dp))
                            Text(s.text, fontSize = 14.sp, color = Ink)
                        }
                        Text(
                            if (expired) "افحصه بالنظر والشم قبل الاستخدام، وإن فسد سجّله كمرمي من الشاشة الرئيسية."
                            else "استخدمه اليوم أو غداً، أو جمّده إن كان يصلح للتجميد.",
                            fontSize = 13.sp, color = Muted,
                        )
                    }
                }
            }
        }
    }
}