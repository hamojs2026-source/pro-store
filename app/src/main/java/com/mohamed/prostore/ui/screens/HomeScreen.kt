package com.mohamed.prostore.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohamed.prostore.data.AppItem
import com.mohamed.prostore.data.SampleData
import com.mohamed.prostore.ui.StoreUiState
import com.mohamed.prostore.ui.components.AppIcon
import com.mohamed.prostore.ui.components.AppRow
import com.mohamed.prostore.ui.components.GlassCard
import com.mohamed.prostore.ui.components.RatingStars
import com.mohamed.prostore.ui.components.formatDownloads
import com.mohamed.prostore.ui.theme.Gold

@Composable
fun HomeScreen(
    state: StoreUiState,
    onAppClick: (AppItem) -> Unit,
    onCategoryClick: (String) -> Unit
) {
    if (state.isLoading) {
        Column(Modifier.padding(32.dp)) { CircularProgressIndicator(color = Gold) }
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column {
                Text("Pro Store", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (state.isOnline) "متجر محمد — متصل بـ Supabase" else "متجر محمد — وضع محلي (اربط Supabase من الإعدادات)",
                    color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp
                )
            }
        }

        // Featured apps — big glass cards, like Play Store / App Store spotlights.
        if (state.featured.isNotEmpty()) {
            item { SectionTitle("المميزة") }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(state.featured, key = { it.stableKey }) { app ->
                        GlassCard(
                            modifier = Modifier
                                .width(280.dp)
                                .clickable { onAppClick(app) }
                        ) {
                            Column {
                                Row {
                                    AppIcon(app, size = 64)
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(app.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                        Text(
                                            SampleData.categoryName(app.category),
                                            color = Gold, fontSize = 12.sp
                                        )
                                        RatingStars(app.rating, starSize = 14)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    app.description,
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 13.sp,
                                    maxLines = 3
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    formatDownloads(app.downloads) + " تحميل",
                                    color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Categories quick row.
        item { SectionTitle("التصنيفات") }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(SampleData.categories, key = { it.id }) { cat ->
                    GlassCard(
                        corner = 18,
                        modifier = Modifier.clickable { onCategoryClick(cat.id) }
                    ) {
                        Text(cat.nameAr, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Top chart.
        item { SectionTitle("الأعلى تقييماً") }
        itemsIndexed(state.topRated, key = { _, app -> app.stableKey }) { index, app ->
            AppRow(app, rank = index + 1) { onAppClick(app) }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
}
