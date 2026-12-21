package com.example.sufra.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.sufra.data.LOCATIONS
import java.io.File
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemScreen(
    onSave: (name: String, location: String, days: Int, photoPath: String?, boughtNow: Boolean, price: Double) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf(LOCATIONS[0]) }
    var days by rememberSaveable { mutableStateOf("3") }
    var price by rememberSaveable { mutableStateOf("") }
    var photoPath by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingPath by rememberSaveable { mutableStateOf<String?>(null) }
    var boughtNow by rememberSaveable { mutableStateOf(true) }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) photoPath = pendingPath else pendingPath?.let { File(it).delete() }
        pendingPath = null
    }

    fun takePhoto() {
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        val file = File(dir, "${UUID.randomUUID()}.jpg")
        pendingPath = file.absolutePath
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        camera.launch(uri)
    }

    val daysInt = days.toIntOrNull() ?: 0
    val canSave = name.isNotBlank() && daysInt > 0

    Scaffold(
        containerColor = Cream,
        topBar = {
            TopAppBar(
                title = { Text("إضافة منتج دائم", fontWeight = FontWeight.ExtraBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "رجوع") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Cream),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(horizontal = 20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF1EADB)),
                contentAlignment = Alignment.Center,
            ) {
                if (photoPath != null) {
                    AsyncImage(
                        model = File(photoPath!!),
                        contentDescription = "صورة المنتج",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Text("لم تُلتقط صورة بعد", color = Muted, fontSize = 14.sp)
                }
            }
            OutlinedButton(
                onClick = { takePhoto() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
            ) { Text(if (photoPath == null) "التقط صورة للمنتج" else "التقط صورة أخرى") }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("اسم المنتج (مثال: خبز صامولي)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text("مكان الحفظ", fontWeight = FontWeight.Bold, color = Ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LOCATIONS.forEach { loc ->
                    FilterChip(
                        selected = location == loc,
                        onClick = { location = loc },
                        label = { Text(loc) },
                        modifier = Modifier.height(44.dp),
                    )
                }
            }

            OutlinedTextField(
                value = days,
                onValueChange = { days = it.filter(Char::isDigit).take(3) },
                label = { Text("مدة الصلاحية المعتادة (بالأيام)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = price,
                onValueChange = { v -> price = v.filter { it.isDigit() || it == '.' }.take(6) },
                label = { Text("سعر الشراء بالريال (اختياري)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("اشتريته اليوم (ابدأ العد الآن)", color = Ink)
                Switch(checked = boughtNow, onCheckedChange = { boughtNow = it })
            }

            Button(
                onClick = { onSave(name, location, daysInt, photoPath, boughtNow, price.toDoubleOrNull() ?: 0.0) },
                enabled = canSave,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenDark),
            ) { Text("حفظ الخانة", fontSize = 16.sp, fontWeight = FontWeight.Bold) }

            Spacer(Modifier.height(24.dp))
        }
    }
}