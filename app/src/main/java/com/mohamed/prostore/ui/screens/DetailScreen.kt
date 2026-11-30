package com.mohamed.prostore.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.mohamed.prostore.data.AppItem
import com.mohamed.prostore.data.SampleData
import com.mohamed.prostore.ui.components.AppIcon
import com.mohamed.prostore.ui.components.GlassCard
import com.mohamed.prostore.ui.components.RatingStars
import com.mohamed.prostore.ui.components.formatDownloads
import com.mohamed.prostore.ui.theme.Gold
import com.mohamed.prostore.ui.theme.Violet

@Composable
fun DetailScreen(
    app: AppItem,
    myRating: Int?,
    onBack: () -> Unit,
    onRate: (Int) -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                }
            }
        }
        item {
            GlassCard {
                Column {
                    Row {
                        AppIcon(app, size = 84)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(app.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text(app.developer, color = Gold, fontSize = 14.sp)
                            Text(
                                SampleData.categoryName(app.category) + " • إصدار " + app.version,
                                color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp
                            )
                            Row {
                                RatingStars(app.rating, starSize = 16)
                                Spacer(Modifier.width(6.dp))
                                Text(String.format("%.1f", app.rating) + " (${app.ratingsCount})")
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        Stat("التحميلات", formatDownloads(app.downloads))
                        Stat("الحجم", if (app.sizeMb > 0) "${app.sizeMb} MB" else "ويب / خفيف")
                        Stat("الإصدار", app.version)
                    }
                    Spacer(Modifier.height(16.dp))
                    if (app.downloadUrl.isNotBlank()) {
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(app.downloadUrl))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Violet),
                            shape = RoundedCornerShape(16.dp)
                        ) { Text("تثبيت / تحميل", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                    } else {
                        GlassCard(corner = 16) {
                            Text(
                                "رابط التحميل سيضاف قريباً من الناشر",
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }
        }

        // Screenshots: real images when URLs exist, gradient placeholders otherwise.
        item { SectionTitle("لقطات الشاشة") }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (app.screenshotUrls.isNotEmpty()) {
                    items(app.screenshotUrls) { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(150.dp).height(280.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }
                } else {
                    items(3) { i ->
                        Box(
                            modifier = Modifier
                                .width(150.dp).height(280.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Violet.copy(alpha = 0.55f), Color(0xFF101826))
                                    )
                                )
                                .padding(12.dp)
                        ) {
                            Text("لقطة ${i + 1}", color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }

        item { SectionTitle("عن التطبيق") }
        item {
            GlassCard { Text(app.description, lineHeight = 22.sp) }
        }

        item { SectionTitle("قيّم التطبيق") }
        item {
            GlassCard {
                Column {
                    RatingStars(
                        rating = (myRating ?: 0).toDouble(),
                        starSize = 34,
                        onRate = onRate
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (myRating != null) "تقييمك: $myRating نجوم — شكراً لك"
                        else "اضغط على النجوم لتقييم التطبيق",
                        color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(value, fontWeight = FontWeight.Bold)
        Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
    }
}
