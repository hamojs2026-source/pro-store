package com.mohamed.prostore.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mohamed.prostore.data.AppItem
import com.mohamed.prostore.ui.StoreUiState
import com.mohamed.prostore.ui.components.AppRow

@Composable
fun SearchScreen(
    state: StoreUiState,
    onQueryChange: (String) -> Unit,
    onAppClick: (AppItem) -> Unit
) {
    val results = state.filtered()
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("ابحث عن تطبيق أو لعبة أو مطوّر") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true
        )
        if (results.isEmpty()) {
            Text(
                "لا توجد نتائج مطابقة",
                color = Color.White.copy(alpha = 0.65f),
                modifier = Modifier.padding(top = 24.dp)
            )
        }
        LazyColumn(
            contentPadding = PaddingValues(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(results, key = { it.stableKey }) { app ->
                AppRow(app) { onAppClick(app) }
            }
        }
    }
}
