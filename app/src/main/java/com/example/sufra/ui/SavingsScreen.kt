package com.example.sufra.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sufra.data.FoodItem
import com.example.sufra.data.WasteEvent
import java.util.Calendar

@Composable
fun SavingsScreen(items: List<FoodItem>, waste: List<WasteEvent>, modifier: Modifier = Modifier) {
    val now = Calendar.getInstance()
    val thisMonth = waste.filter {
        val c = Calendar.getInstance().apply { timeInMillis = it.at }
        c.get(Calendar.MONTH) == now.get(Calendar.MONTH) && c.get(Calendar.YEAR) == now.get(Calendar.YEAR)
    }
    val total = thisMonth.sumOf { it.price }
    val top = thisMonth.groupBy { it.name }.maxByOrNull { it.value.size }
    val expiredNow = items.filter { !it.needsRestock && (it.daysLeft() ?: 0) < 0 }
    val expiredValue = expiredNow.sumOf { it.price }

    Column(
        modifier.fillMaxSize().padding(horizontal = 20.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenTitle("تقرير التوفير")

        InfoCard {
            Text("هدر هذا الشهر", fontSize = 14.sp, color = Muted)
            Text("${"%.0f".format(total)} ريال", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = GreenDark)
            Text(
                if (thisMonth.isEmpty()) "لم تسجّل أي هدر هذا الشهر. ممتاز!"
                else "${thisMonth.size} من الأغراض رُميت بعد أن فسدت",
                fontSize = 14.sp, color = Ink,
            )
        }

        if (top != null) {
            InfoCard {
                Text("أكثر منتج يفسد عندك", fontSize = 14.sp, color = Muted)
                Text(top.key, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Text("رُمي ${top.value.size} مرات هذا الشهر. جرّب شراء كمية أقل منه.", fontSize = 14.sp, color = Ink)
            }
        }

        if (expiredNow.isNotEmpty()) {
            InfoCard {
                Text("منتهية الآن في ثلاجتك", fontSize = 14.sp, color = Muted)
                Text("${expiredNow.size} أغراض", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                Text(
                    expiredNow.joinToString("، ") { it.name } +
                            (if (expiredValue > 0) " — بقيمة ${"%.0f".format(expiredValue)} ريال" else ""),
                    fontSize = 14.sp, color = Ink,
                )
                Text(
                    "افحصها بالنظر والشم، وإن فسدت اضغط مطولاً على الخانة واختر «فسد ورميته».",
                    fontSize = 13.sp, color = Muted,
                )
            }
        }

        Text(
            "ليحسب التقرير قيمة الهدر، أدخل سعر المنتج عند إضافته.",
            fontSize = 12.sp, color = Muted,
        )
        Spacer(Modifier.height(16.dp))
    }
}