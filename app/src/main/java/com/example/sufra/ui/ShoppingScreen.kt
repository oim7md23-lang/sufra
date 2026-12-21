package com.example.sufra.ui

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sufra.data.FoodItem

@Composable
fun ShoppingScreen(
    items: List<FoodItem>,
    onBought: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val list = items.filter { it.needsRestock }

    Column(modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        ScreenTitle("قائمة التسوق")
        if (list.isEmpty()) {
            EmptyHint("القائمة فارغة.\nاضغط مطولاً على أي خانة واختر «خلص» لتُضاف هنا.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(list, key = { it.id }) { item ->
                    InfoCard {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(item.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
                                Text(item.location, fontSize = 13.sp, color = Muted)
                            }
                            Button(
                                onClick = { onBought(item.id) },
                                modifier = Modifier.heightIn(min = 44.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GreenDark),
                            ) { Text("اشتريته") }
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    val text = "قائمة التسوق:\n" + list.joinToString("\n") { "• ${it.name}" }
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(Intent.createChooser(send, "شارك القائمة"))
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
            ) { Text("شارك القائمة مع الأسرة") }
        }
    }
}