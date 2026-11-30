package com.mohamed.prostore.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohamed.prostore.data.AppItem
import com.mohamed.prostore.data.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoreUiState(
    val apps: List<AppItem> = emptyList(),
    val isLoading: Boolean = true,
    val isOnline: Boolean = false,
    val query: String = "",
    val selectedCategory: String? = null,
    val selectedApp: AppItem? = null,
    val myRatings: Map<String, Int> = emptyMap(),
    val message: String? = null
) {
    val featured: List<AppItem> get() = apps.filter { it.featured }
    val topRated: List<AppItem> get() = apps.sortedByDescending { it.rating }
    fun filtered(): List<AppItem> = apps.filter { app ->
        (selectedCategory == null || app.category == selectedCategory) &&
            (query.isBlank() || app.name.contains(query, ignoreCase = true) ||
                app.developer.contains(query, ignoreCase = true) ||
                app.description.contains(query, ignoreCase = true))
    }
}

class StoreViewModel(
    private val repository: AppRepository = AppRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(StoreUiState(isOnline = repository.isOnline))
    val state: StateFlow<StoreUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val apps = repository.fetchApps()
            _state.update { it.copy(apps = apps, isLoading = false, isOnline = repository.isOnline) }
        }
    }

    fun setQuery(q: String) = _state.update { it.copy(query = q) }
    fun setCategory(id: String?) = _state.update { it.copy(selectedCategory = id) }
    fun openApp(app: AppItem?) = _state.update { it.copy(selectedApp = app) }
    fun clearMessage() = _state.update { it.copy(message = null) }

    fun rate(app: AppItem, stars: Int) {
        _state.update { it.copy(myRatings = it.myRatings + (app.stableKey to stars)) }
        viewModelScope.launch {
            repository.submitRating(app, stars)
            // Recompute a simple blended average for immediate feedback.
            val localAvg = repository.localAverageFor(app)
            if (localAvg != null) {
                _state.update { s ->
                    val newApps = s.apps.map { a ->
                        if (a.stableKey == app.stableKey) {
                            val total = a.rating * a.ratingsCount + localAvg
                            val count = a.ratingsCount + 1
                            a.copy(rating = total / count, ratingsCount = count)
                        } else a
                    }
                    s.copy(
                        apps = newApps,
                        selectedApp = newApps.firstOrNull { it.stableKey == app.stableKey } ?: s.selectedApp,
                        message = "شكراً! تم تسجيل تقييمك $stars نجوم"
                    )
                }
            }
        }
    }

    fun publish(app: AppItem) {
        viewModelScope.launch {
            val storedOnline = repository.publishApp(app)
            val apps = repository.fetchApps()
            _state.update {
                it.copy(
                    apps = apps,
                    message = if (storedOnline) {
                        "تم نشر «${app.name}» في المتجر"
                    } else {
                        "تمت إضافة «${app.name}» محلياً على الجهاز (اربط Supabase للنشر الدائم)"
                    }
                )
            }
        }
    }
}
