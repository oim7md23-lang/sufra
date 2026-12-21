package com.example.sufra.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.sufra.data.FoodItem
import com.example.sufra.data.LOCATIONS
import java.io.File
import java.util.Calendar
import kotlin.math.abs

private val tints = listOf(
    Color(0xFFF6E7C8) to Color(0xFF8A5A12),
    Color(0xFFDCEBF5) to Color(0xFF1D5A82),
    Color(0xFFF9DDD2) to Color(0xFF9A3B16),
    Color(0xFFDDEBDD) to Color(0xFF2F6B4F),
)

@Composable
fun HomeContent(
    items: List<FoodItem>,
    onBell: () -> Unit,
    onBought: (String) -> Unit,
    onMarkOut: (String) -> Unit,
    onDiscard: (String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by rememberSaveable { mutableStateOf("الكل") }
    var toAction by remember { mutableStateOf<FoodItem?>(null) }

    val visible = (if (filter == "الكل") items else items.filter { it.location == filter })
        .sortedBy { if (it.needsRestock) Int.MAX_VALUE else (it.daysLeft() ?: (Int.MAX_VALUE - 1)) }
    val active = items.filter { !it.needsRestock }
    val expiringCount = active.count { (it.daysLeft() ?: Int.MAX_VALUE) <= 7 }
    val soonest = active.filter { it.daysLeft() != null }.minByOrNull { it.daysLeft()!! }
    val alertsCount = alertItems(items).size

    Column(modifier.fillMaxSize()) {
        Header(alertsCount, onBell)
        AlertCard(expiringCount, soonest)
        FilterRow(filter) { filter = it }
        SectionTitle()

        if (visible.isEmpty()) {
            EmptyHint(
                if (items.isEmpty()) "ثلاجتك فارغة هنا.\nاضغط (+) لإضافة أول منتج دائم."
                else "لا توجد أغراض في هذا القسم.",
                Modifier.weight(1f),
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 88.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(visible, key = { it.id }) { item ->
                    FoodCard(item, onBought = { onBought(item.id) }, onLongPress = { toAction = item })
                }
            }
        }
    }

    toAction?.let { item ->
        AlertDialog(
            onDismissRequest = { toAction = null },
            title = { Text(item.name) },
            text = {
                Column {
                    TextButton(onClick = { onMarkOut(item.id); toAction = null }) {
                        Text("خلص — أضفه لقائمة التسوق")
                    }
                    TextButton(onClick = { onDiscard(item.id); toAction = null }) {
                        Text("فسد ورميته (يُسجَّل في التوفير)")
                    }
                    TextButton(onClick = { onDelete(item.id); toAction = null }) {
                        Text("حذف الخانة نهائياً")
                    }
                }
            },
            confirmButton = { TextButton(onClick = { toAction = null }) { Text("إلغاء") } },
        )
    }
}

@Composable
private fun Header(alertsCount: Int, onBell: () -> Unit) {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = if (hour < 12) "صباح الخير" else "مساء الخير"
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(greeting, fontSize = 14.sp, color = Muted)
            Text("ثلاجتك اليوم", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = GreenDark)
        }
        IconButton(
            onClick = onBell,
            modifier = Modifier.size(44.dp).background(Color.White, CircleShape).border(1.dp, BorderColor, CircleShape),
        ) {
            BadgedBox(badge = { if (alertsCount > 0) Badge { Text("$alertsCount") } }) {
                Icon(Icons.Default.Notifications, contentDescription = "التنبيهات", tint = Ink)
            }
        }
    }
}

@Composable
private fun AlertCard(count: Int, soonest: FoodItem?) {
    val title = when (count) {
        0 -> "كل شيء بحالة جيدة"
        1 -> "غرض واحد ينتهي هذا الأسبوع"
        2 -> "غرضان ينتهيان هذا الأسبوع"
        in 3..10 -> "$count أغراض تنتهي هذا الأسبوع"
        else -> "$count غرضاً ينتهي هذا الأسبوع"
    }
    val sub = soonest?.let { "الأقرب: ${it.name} — ${statusOf(it).text}" }
        ?: "أضف منتجاً واضغط «اشتريته اليوم» لتبدأ المتابعة"
    Column(
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .fillMaxWidth()
            .background(GreenDark, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("يحتاج قراراً قريباً", fontSize = 15.sp, color = Color.White.copy(alpha = 0.85f))
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        Text(sub, fontSize = 14.sp, color = Color.White.copy(alpha = 0.9f))
    }
}

@Composable
private fun FilterRow(selected: String, onSelect: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(listOf("الكل") + LOCATIONS) { f ->
            val isSelected = f == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(f) },
                label = { Text(f, fontSize = 14.sp) },
                modifier = Modifier.height(44.dp),
                shape = RoundedCornerShape(22.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White,
                    selectedContainerColor = Ink,
                    selectedLabelColor = Color.White,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = BorderColor,
                    selectedBorderColor = Ink,
                ),
            )
        }
    }
}

@Composable
private fun SectionTitle() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text("أغراضي الدائمة", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text("اضغط مطولاً على الخانة للخيارات", fontSize = 12.sp, color = Muted)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FoodCard(item: FoodItem, onBought: () -> Unit, onLongPress: () -> Unit) {
    val status = statusOf(item)
    val (bg, fg) = tints[abs(item.name.hashCode()) % tints.size]
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderColor),
    ) {
        Column(
            modifier = Modifier
                .combinedClickable(onClick = { }, onLongClick = onLongPress)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg),
                contentAlignment = Alignment.Center,
            ) {
                if (item.photoPath != null) {
                    AsyncImage(
                        model = File(item.photoPath),
                        contentDescription = item.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Text(item.name.take(1), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = fg)
                }
            }
            Text(item.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).background(status.color, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text(status.text, fontSize = 13.sp, color = Color(0xFF3D4A42))
            }
            Button(
                onClick = onBought,
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFEEF4EF),
                    contentColor = GreenDark,
                ),
                contentPadding = PaddingValues(0.dp),
            ) { Text("اشتريته اليوم", fontSize = 14.sp, fontWeight = FontWeight.Bold) }
        }
    }
}