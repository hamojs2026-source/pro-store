package com.mohamed.prostore.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohamed.prostore.data.AppItem
import com.mohamed.prostore.data.SampleData
import com.mohamed.prostore.ui.theme.Violet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublishScreen(onPublish: (AppItem) -> Unit) {
    var name by remember { mutableStateOf("") }
    var developer by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(SampleData.categories.first().id) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf("") }
    var iconUrl by remember { mutableStateOf("") }
    var downloadUrl by remember { mutableStateOf("") }
    var screenshotUrl by remember { mutableStateOf("") }
    var version by remember { mutableStateOf("1.0.0") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("انشر تطبيقك", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(
            "انشر لعبتك أو تطبيقك في المتجر. مع Supabase يُحفظ النشر دائماً، وبدونه يُحفظ محلياً على الجهاز.",
            color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp
        )

        Field(name, { name = it }, "اسم التطبيق / اللعبة *")
        Field(developer, { developer = it }, "اسم المطوّر *")

        ExposedDropdownMenuBox(
            expanded = categoryExpanded,
            onExpandedChange = { categoryExpanded = it }
        ) {
            OutlinedTextField(
                value = SampleData.categoryName(category),
                onValueChange = {},
                readOnly = true,
                label = { Text("التصنيف") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = categoryExpanded,
                onDismissRequest = { categoryExpanded = false }
            ) {
                SampleData.categories.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat.nameAr) },
                        onClick = { category = cat.id; categoryExpanded = false }
                    )
                }
            }
        }

        Field(description, { description = it }, "الوصف", singleLine = false)
        Field(iconUrl, { iconUrl = it }, "رابط الأيقونة (اختياري)")
        Field(downloadUrl, { downloadUrl = it }, "رابط التحميل / APK *")
        Field(screenshotUrl, { screenshotUrl = it }, "رابط لقطة شاشة (اختياري)")
        Field(version, { version = it }, "الإصدار")

        if (error != null) {
            Text(error!!, color = Color(0xFFFF7A7A), fontSize = 13.sp)
        }

        Button(
            onClick = {
                when {
                    name.isBlank() -> error = "اكتب اسم التطبيق"
                    developer.isBlank() -> error = "اكتب اسم المطوّر"
                    downloadUrl.isBlank() -> error = "أضف رابط التحميل"
                    !downloadUrl.startsWith("http") -> error = "رابط التحميل يجب أن يبدأ بـ http"
                    else -> {
                        error = null
                        onPublish(
                            AppItem(
                                id = "local-" + System.currentTimeMillis(),
                                name = name.trim(),
                                developer = developer.trim(),
                                category = category,
                                description = description.trim(),
                                iconUrl = iconUrl.trim(),
                                downloadUrl = downloadUrl.trim(),
                                screenshotUrls = listOf(screenshotUrl.trim()).filter { it.isNotBlank() },
                                version = version.trim().ifBlank { "1.0.0" },
                                featured = false
                            )
                        )
                        name = ""; developer = ""; description = ""
                        iconUrl = ""; downloadUrl = ""; screenshotUrl = ""
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Violet),
            shape = RoundedCornerShape(16.dp)
        ) { Text("نشر في المتجر", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
    }
}

@Composable
private fun Field(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        modifier = Modifier.fillMaxWidth()
    )
}
