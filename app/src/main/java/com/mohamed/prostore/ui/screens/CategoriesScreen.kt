package com.mohamed.prostore.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import com.mohamed.prostore.ui.components.AppRow
import com.mohamed.prostore.ui.components.GlassCard

@Composable
fun CategoriesScreen(
    state: StoreUiState,
    onCategoryClick: (String?) -> Unit,
    onAppClick: (AppItem) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("التصنيفات", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 14.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(SampleData.categories, key = { it.id }) { cat ->
                val selected = state.selectedCategory == cat.id
                GlassCard(
                    modifier = Modifier.clickable {
                        onCategoryClick(if (selected) null else cat.id)
                    }
                ) {
                    Column {
                        Text(cat.nameAr, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(
                            if (selected) "محدد — اضغط للإلغاء" else "اضغط للتصفية",
                            color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp
                        )
                    }
                }
            }
        }
        val list = state.filtered()
        val selected = state.selectedCategory
        Text(
            if (selected == null) "كل التطبيقات"
            else "نتائج: " + SampleData.categoryName(selected),
            fontWeight = FontWeight.SemiBold
        )
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(list, key = { it.stableKey }) { app ->
                AppRow(app) { onAppClick(app) }
            }
        }
    }
}
