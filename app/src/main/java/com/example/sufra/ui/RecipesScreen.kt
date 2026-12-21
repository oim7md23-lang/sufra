package com.example.sufra.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sufra.data.FoodItem

data class Recipe(
    val title: String,
    val keys: List<String>,
    val ingredients: String,
    val steps: String,
)

private val RECIPES = listOf(
    Recipe(
        "كبسة دجاج", listOf("دجاج", "أرز", "رز"),
        "دجاج، أرز بسمتي، بصل، طماطم، بهارات الكبسة، زيت",
        "١) حمّر البصل في الزيت ثم أضف الدجاج حتى يتحمّر.\n٢) أضف الطماطم والبهارات وقليلاً من الماء ودعه ينضج.\n٣) أضف الأرز المنقوع وماءً بقدر مرة ونصف حجم الأرز.\n٤) غطِّ على نار هادئة حتى ينضج الأرز."
    ),
    Recipe(
        "سلطة عربية", listOf("خيار", "طماطم", "بندورة", "خس"),
        "خيار، طماطم، بصل، عصير ليمون، زيت زيتون، ملح",
        "١) قطّع الخضار مكعبات صغيرة.\n٢) اخلطها مع الليمون والزيت والملح وقدّمها فوراً."
    ),
    Recipe(
        "بان كيك الموز", listOf("موز", "حليب", "بيض"),
        "موز ناضج، بيض، حليب، دقيق، ملعقة سكر، بيكنج بودر",
        "١) اهرس الموز واخلطه مع البيض والحليب.\n٢) أضف الدقيق والبيكنج بودر وحرّك حتى يتجانس.\n٣) اسكب كمية صغيرة على مقلاة ساخنة، واقلبه عند ظهور الفقاعات."
    ),
    Recipe(
        "فتة الخبز باللبن", listOf("خبز", "لبن", "زبادي"),
        "خبز يابس، لبن أو زبادي، ثوم مهروس، زيت، نعناع",
        "١) قطّع الخبز وحمّصه في الفرن أو المقلاة.\n٢) اخلط اللبن مع الثوم والملح.\n٣) رتّب الخبز في الصحن، واسكب اللبن، وزيّن بالنعناع."
    ),
    Recipe(
        "شكشوكة", listOf("بيض", "طماطم"),
        "بيض، طماطم، بصل، فلفل، ثوم، ملح وبهارات",
        "١) حمّر البصل والثوم، ثم أضف الطماطم والفلفل حتى تنضج.\n٢) اصنع حفراً صغيرة واكسر فيها البيض.\n٣) غطِّ حتى يتماسك البيض وقدّمها بالخبز."
    ),
    Recipe(
        "شوربة خضار", listOf("جزر", "بطاط", "كوسا", "بصل"),
        "جزر، بطاطس، كوسا، بصل، مرق، ملح وفلفل",
        "١) قطّع الخضار وحمّر البصل قليلاً.\n٢) أضف باقي الخضار والمرق واتركها تغلي حتى تنضج.\n٣) اهرس جزءاً منها إن أحببت قواماً أكثف."
    ),
    Recipe(
        "بودينغ الخبز", listOf("خبز", "حليب", "بيض"),
        "خبز يابس، حليب، بيض، سكر، فانيلا",
        "١) قطّع الخبز في طبق.\n٢) اخلط الحليب والبيض والسكر والفانيلا وصبّها عليه.\n٣) اتركه يتشرب عشر دقائق ثم اخبزه حتى يتماسك."
    ),
)

private data class Suggestion(val recipe: Recipe, val used: List<FoodItem>)

@Composable
fun RecipesScreen(items: List<FoodItem>, modifier: Modifier = Modifier) {
    val stock = items.filter { !it.needsRestock && it.daysLeft() != null }
    val suggestions = RECIPES.mapNotNull { r ->
        val used = stock.filter { item -> r.keys.any { k -> item.name.contains(k) } }
        if (used.isEmpty()) null else Suggestion(r, used)
    }.sortedWith(
        compareBy<Suggestion> { s -> s.used.minOf { it.daysLeft()!! } }
            .thenByDescending { it.used.size }
    )

    Column(modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        ScreenTitle("وصفات من ثلاجتك")
        if (suggestions.isEmpty()) {
            EmptyHint("لا توجد وصفات مناسبة الآن.\nأضف أغراضاً واضغط «اشتريته اليوم»، وسنقترح عليك وصفات تناسبها.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(suggestions, key = { it.recipe.title }) { RecipeCard(it.recipe, it.used) }
            }
        }
    }
}

@Composable
private fun RecipeCard(r: Recipe, used: List<FoodItem>) {
    var open by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.dp, BorderColor, RoundedCornerShape(18.dp))
            .clickable { open = !open }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(r.title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text(
            "من ثلاجتك: " + used.joinToString("، ") { "${it.name} (${statusOf(it).text})" },
            fontSize = 13.sp, color = Muted,
        )
        if (open) {
            Text("المكونات: ${r.ingredients}", fontSize = 14.sp, color = Ink)
            Text(r.steps, fontSize = 14.sp, color = Ink)
        } else {
            Text("اضغط لعرض الطريقة", fontSize = 12.sp, color = GreenDark)
        }
    }
}