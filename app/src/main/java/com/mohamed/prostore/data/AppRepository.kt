package com.mohamed.prostore.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Single source of truth for the catalogue.
 *
 * - If Supabase is configured (BuildConfig values set at build time), apps
 *   are read from / written to the PostgREST API.
 * - Any network failure, or no Supabase config at all, falls back to
 *   [SampleData] so the store always opens with real content.
 * - Apps published while offline (or before Supabase exists) are kept in
 *   an in-memory local list for the session and merged into results.
 */
class AppRepository(
    private val api: SupabaseApi? = SupabaseApi.createOrNull()
) {
    private val localPublished = mutableListOf<AppItem>()
    private val localRatings = mutableMapOf<String, MutableList<Int>>()

    val isOnline: Boolean get() = api != null

    suspend fun fetchApps(): List<AppItem> = withContext(Dispatchers.IO) {
        val remote: List<AppItem> = if (api != null) {
            try {
                api.getApps(SupabaseConfig.authHeaders())
            } catch (e: Exception) {
                SampleData.apps
            }
        } else {
            SampleData.apps
        }
        // Locally published apps first, then remote/sample, de-duplicated.
        (localPublished + remote).distinctBy { it.stableKey }
    }

    /** Returns true if the app was stored in Supabase, false if kept locally only. */
    suspend fun publishApp(app: AppItem): Boolean = withContext(Dispatchers.IO) {
        if (api != null) {
            try {
                api.createApp(
                    SupabaseConfig.authHeaders(prefer = "return=representation"),
                    app.copy(id = null)
                )
                return@withContext true
            } catch (e: Exception) {
                // fall through to local storage
            }
        }
        localPublished.add(0, app)
        false
    }

    /** Records a rating. Returns true if it reached Supabase. */
    suspend fun submitRating(app: AppItem, stars: Int, userName: String = "زائر"): Boolean =
        withContext(Dispatchers.IO) {
            val list = localRatings.getOrPut(app.stableKey) { mutableListOf() }
            list.add(stars)
            if (api != null && app.id != null && !app.id.startsWith("local-") && !app.id.startsWith("sample-")) {
                try {
                    api.createRating(
                        SupabaseConfig.authHeaders(),
                        RatingDto(appId = app.id, appName = app.name, userName = userName, stars = stars)
                    )
                    return@withContext true
                } catch (e: Exception) {
                    // kept locally
                }
            }
            false
        }

    /** Average of ratings given on this device during the session, if any. */
    fun localAverageFor(app: AppItem): Double? =
        localRatings[app.stableKey]?.takeIf { it.isNotEmpty() }?.average()
}
