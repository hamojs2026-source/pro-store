package com.mohamed.prostore.data

import com.mohamed.prostore.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HeaderMap
import retrofit2.http.POST

/**
 * Supabase connection settings, injected at build time via BuildConfig
 * (see app/build.gradle.kts). Empty = not connected yet, and the
 * repository falls back to [SampleData] so the app still runs.
 */
object SupabaseConfig {
    val url: String = BuildConfig.SUPABASE_URL
    val anonKey: String = BuildConfig.SUPABASE_ANON_KEY
    val isConfigured: Boolean = url.isNotBlank() && anonKey.isNotBlank()

    fun authHeaders(prefer: String? = null): Map<String, String> {
        val headers = mutableMapOf(
            "apikey" to anonKey,
            "Authorization" to "Bearer $anonKey",
            "Content-Type" to "application/json"
        )
        if (prefer != null) headers["Prefer"] = prefer
        return headers
    }
}

/** Minimal PostgREST interface for the tables in supabase_schema.sql. */
interface SupabaseApi {

    @GET("rest/v1/apps?select=*&order=downloads.desc")
    suspend fun getApps(@HeaderMap headers: Map<String, String>): List<AppItem>

    @POST("rest/v1/apps")
    suspend fun createApp(
        @HeaderMap headers: Map<String, String>,
        @Body app: AppItem
    ): List<AppItem>

    @POST("rest/v1/ratings")
    suspend fun createRating(
        @HeaderMap headers: Map<String, String>,
        @Body rating: RatingDto
    )

    companion object {
        fun createOrNull(): SupabaseApi? {
            if (!SupabaseConfig.isConfigured) return null
            val baseUrl = SupabaseConfig.url.trimEnd('/') + "/"
            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(SupabaseApi::class.java)
        }
    }
}
