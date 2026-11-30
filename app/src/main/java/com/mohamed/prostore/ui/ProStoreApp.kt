package com.mohamed.prostore.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mohamed.prostore.ui.screens.CategoriesScreen
import com.mohamed.prostore.ui.screens.DetailScreen
import com.mohamed.prostore.ui.screens.HomeScreen
import com.mohamed.prostore.ui.screens.PublishScreen
import com.mohamed.prostore.ui.screens.SearchScreen
import com.mohamed.prostore.ui.theme.StoreBackgroundBrush

private enum class Tab(val label: String, val icon: ImageVector) {
    Home("الرئيسية", Icons.Filled.Home),
    Categories("التصنيفات", Icons.Filled.Category),
    Search("البحث", Icons.Filled.Search),
    Publish("انشر", Icons.Filled.AddCircle)
}

@Composable
fun ProStoreApp(viewModel: StoreViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    var tab by remember { mutableStateOf(Tab.Home) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Box(Modifier.fillMaxSize().background(StoreBackgroundBrush)) {
        val selectedApp = state.selectedApp
        if (selectedApp != null) {
            DetailScreen(
                app = selectedApp,
                myRating = state.myRatings[selectedApp.stableKey],
                onBack = { viewModel.openApp(null) },
                onRate = { stars -> viewModel.rate(selectedApp, stars) }
            )
        } else {
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbar) },
                bottomBar = {
                    NavigationBar(containerColor = Color(0xCC12121C)) {
                        Tab.entries.forEach { t ->
                            NavigationBarItem(
                                selected = tab == t,
                                onClick = { tab = t },
                                icon = { Icon(t.icon, contentDescription = t.label) },
                                label = { Text(t.label) }
                            )
                        }
                    }
                }
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    when (tab) {
                        Tab.Home -> HomeScreen(
                            state = state,
                            onAppClick = { viewModel.openApp(it) },
                            onCategoryClick = { cat ->
                                viewModel.setCategory(cat)
                                tab = Tab.Categories
                            }
                        )
                        Tab.Categories -> CategoriesScreen(
                            state = state,
                            onCategoryClick = { viewModel.setCategory(it) },
                            onAppClick = { viewModel.openApp(it) }
                        )
                        Tab.Search -> SearchScreen(
                            state = state,
                            onQueryChange = { viewModel.setQuery(it) },
                            onAppClick = { viewModel.openApp(it) }
                        )
                        Tab.Publish -> PublishScreen(
                            onPublish = { app ->
                                viewModel.publish(app)
                                tab = Tab.Home
                            }
                        )
                    }
                }
            }
        }
    }
}
