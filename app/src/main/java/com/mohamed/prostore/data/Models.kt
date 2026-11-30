package com.mohamed.prostore.data

import com.google.gson.annotations.SerializedName

/**
 * One app/game listed in the store.
 * Field names match the `apps` table in supabase_schema.sql (PostgREST JSON).
 */
data class AppItem(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String = "",
    @SerializedName("developer") val developer: String = "",
    @SerializedName("category") val category: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("icon_url") val iconUrl: String = "",
    @SerializedName("download_url") val downloadUrl: String = "",
    @SerializedName("screenshot_urls") val screenshotUrls: List<String> = emptyList(),
    @SerializedName("rating") val rating: Double = 0.0,
    @SerializedName("ratings_count") val ratingsCount: Int = 0,
    @SerializedName("downloads") val downloads: Int = 0,
    @SerializedName("size_mb") val sizeMb: Double = 0.0,
    @SerializedName("version") val version: String = "1.0.0",
    @SerializedName("featured") val featured: Boolean = false,
    @SerializedName("created_at") val createdAt: String? = null
) {
    /** Stable key for Compose lists, whether the row came from Supabase or local data. */
    val stableKey: String get() = id ?: (name + "|" + developer)
}

/** A store category. `id` is the slug stored in apps.category. */
data class StoreCategory(
    val id: String,
    val nameAr: String
)

/** Body of a POST to the `ratings` table. */
data class RatingDto(
    @SerializedName("app_id") val appId: String?,
    @SerializedName("app_name") val appName: String,
    @SerializedName("user_name") val userName: String = "زائر",
    @SerializedName("stars") val stars: Int,
    @SerializedName("comment") val comment: String = ""
)
