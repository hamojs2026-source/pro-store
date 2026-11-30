package com.mohamed.prostore.data

/**
 * Local fallback / sample catalogue.
 * The store is fully usable with this data before Supabase is connected.
 * Mohamed's own two games are listed first; the rest are clearly sample
 * entries he can delete or replace from the Publish screen / Supabase table.
 * iconUrl / downloadUrl are intentionally empty where no real link exists
 * yet — the UI shows a generated gradient icon and a "link coming soon"
 * state instead of inventing URLs.
 */
object SampleData {

    val categories: List<StoreCategory> = listOf(
        StoreCategory("games", "ألعاب"),
        StoreCategory("simulation", "محاكاة"),
        StoreCategory("racing", "سباقات"),
        StoreCategory("tools", "أدوات"),
        StoreCategory("education", "تعليم"),
        StoreCategory("entertainment", "ترفيه")
    )

    fun categoryName(id: String): String =
        categories.firstOrNull { it.id == id }?.nameAr ?: id

    val apps: List<AppItem> = listOf(
        AppItem(
            id = "local-microbus-life",
            name = "لعبة حياة ميكروباص",
            developer = "Mohamed",
            category = "simulation",
            description = "محاكاة واقعية لحياة سواق ميكروباص في القاهرة: سواقة، ركاب، أجرة، " +
                "بنزين وورشة وسمعة. هدفك تجمع 20,000 جنيه في 20 يوم وتشتري عربيتك، " +
                "مع وردية ليل بأجرة أعلى.",
            rating = 4.8,
            ratingsCount = 12,
            downloads = 150,
            sizeMb = 0.0,
            version = "1.2.0",
            featured = true
        ),
        AppItem(
            id = "local-zero-cairo",
            name = "من الصفر في القاهرة",
            developer = "Mohamed",
            category = "simulation",
            description = "لعبة حياة ثلاثية الأبعاد: شاب يبدأ من الصفر في القاهرة، " +
                "يمشي في حي حقيقي، يدخل بيته ويطلع السلالم، يركب ميكروباص، يدور على " +
                "شغل من موقع التوظيف ويشتغل كل يوم لحد ما يجمع فلوس ويفتح مشروعه.",
            rating = 4.9,
            ratingsCount = 9,
            downloads = 120,
            sizeMb = 0.0,
            version = "1.3.0",
            featured = true
        ),
        AppItem(
            id = "sample-notes",
            name = "مفكرتي (مثال)",
            developer = "Pro Store Samples",
            category = "tools",
            description = "تطبيق مثال لعرض شكل القوائم في المتجر. استبدله بتطبيقك الحقيقي من شاشة «انشر تطبيقك».",
            rating = 4.2,
            ratingsCount = 5,
            downloads = 40,
            sizeMb = 8.5,
            version = "0.9.0",
            featured = false
        ),
        AppItem(
            id = "sample-race",
            name = "سباق الشوارع (مثال)",
            developer = "Pro Store Samples",
            category = "racing",
            description = "لعبة مثال لعرض تصنيف السباقات وصفحة التفاصيل والتقييمات داخل المتجر.",
            rating = 4.0,
            ratingsCount = 3,
            downloads = 25,
            sizeMb = 120.0,
            version = "0.5.0",
            featured = false
        )
    )
}
