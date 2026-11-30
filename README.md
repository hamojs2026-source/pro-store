# Pro Store — متجر تطبيقات وألعاب (أندرويد)

متجر أندرويد حقيقي بلغة **Kotlin** وواجهات **Jetpack Compose**، بتصميم زجاجي فخم
(Glassmorphism: بطاقات شفافة، حدود ناعمة، تدرّجات بنفسجي وذهبي على خلفية داكنة)،
وفيه أهم خصائص متاجر مثل Google Play و App Store:

- **الرئيسية:** تطبيقات مميزة، تصنيفات سريعة، وقائمة «الأعلى تقييماً»
- **بحث:** بالاسم أو المطوّر أو الوصف
- **تصنيفات:** ألعاب، محاكاة، سباقات، أدوات، تعليم، ترفيه — مع تصفية فورية
- **صفحة تفاصيل لكل تطبيق:** أيقونة، تقييم بالنجوم، عدد التحميلات، الحجم، الإصدار،
  لقطات شاشة، وصف، وزر **تثبيت / تحميل** يفتح رابط التحميل
- **انشر تطبيقك:** نموذج نشر كامل (الاسم، المطوّر، التصنيف، الوصف، روابط الأيقونة
  والتحميل ولقطة الشاشة، الإصدار)
- **تقييمات:** أي مستخدم يقدر يقيّم أي تطبيق بالنجوم من صفحة التفاصيل

> المشروع **يشتغل فوراً من غير أي حسابات**: لو Supabase غير مربوط، يعرض بيانات
> محلية تجريبية (أولها لعبتا محمد: «لعبة حياة ميكروباص» و«من الصفر في القاهرة»)
> والنشر والتقييم يشتغلوا محلياً على الجهاز. ولو ربطت Supabase، نفس الشاشات
> تشتغل على قاعدة البيانات الحقيقية من غير تغيير في الواجهات.

---

## بنية المشروع

```
pro-store/
├── README.md
├── supabase_schema.sql          # جداول Supabase: categories / apps / ratings + ملاحظات التخزين
├── settings.gradle.kts
├── build.gradle.kts             # إصدارات الإضافات (AGP 8.5.2 / Kotlin 2.0.20)
├── gradle/wrapper/              # إعدادات Gradle 8.7
├── .github/workflows/
│   └── build-apk.yml            # بناء APK تلقائي على GitHub Actions
└── app/
    ├── build.gradle.kts         # إعدادات التطبيق + حقن مفاتيح Supabase وقت البناء
    └── src/main/
        ├── AndroidManifest.xml
        └── java/com/mohamed/prostore/
            ├── MainActivity.kt
            ├── data/
            │   ├── Models.kt        # AppItem / StoreCategory / RatingDto (نفس أعمدة قاعدة البيانات)
            │   ├── SampleData.kt    # البيانات المحلية الاحتياطية
            │   ├── SupabaseApi.kt   # واجهة REST (PostgREST) + إعدادات الاتصال
            │   └── AppRepository.kt # Supabase أولاً، وبيانات محلية عند غيابه أو فشل الشبكة
            └── ui/
                ├── ProStoreApp.kt   # التنقل السفلي + إدارة الشاشات
                ├── StoreViewModel.kt
                ├── theme/Theme.kt   # الألوان والتدرجات الزجاجية
                ├── components/Glass.kt  # بطاقة زجاجية، أيقونة تطبيق، نجوم تقييم، صف تطبيق
                └── screens/
                    ├── HomeScreen.kt
                    ├── SearchScreen.kt
                    ├── CategoriesScreen.kt
                    ├── DetailScreen.kt
                    └── PublishScreen.kt
```

المتطلبات: Android Studio (أو JDK 17 + Gradle 8.7)، ‏compileSdk 34،
أقل إصدار أندرويد مدعوم: **Android 8 (API 26)**.

---

## ربط Supabase (قاعدة البيانات)

1. اعمل مشروع جديد على [supabase.com](https://supabase.com).
2. من **SQL Editor** شغّل محتوى ملف `supabase_schema.sql` كله مرة واحدة —
   ده بينشئ جداول `categories` و`apps` و`ratings` وسياسات القراءة/الإضافة (RLS)
   وبيزرع التصنيفات ولعبتيك كمثال.
3. (اختياري) من **Storage** اعمل Bucket عام اسمه `app-files` وارفع فيه ملفات
   الـ APK والأيقونات ولقطات الشاشة — التفاصيل والروابط مشروحة آخر ملف الـ SQL.
4. هات القيمتين دول من **Project Settings → API**:
   - `SUPABASE_URL` — رابط المشروع (Project URL)
   - `SUPABASE_ANON_KEY` — مفتاح `anon public`
   > لا تستخدم مفتاح `service_role` في التطبيق أبداً؛ ده سري ويعيش على السيرفر بس.

### تمرير القيم وقت البناء (من غير ما تكتبها في الكود)

القيم بتتحقن في `BuildConfig` وقت البناء بإحدى طريقتين:

**أ) خصائص Gradle** — أضفها في `~/.gradle/gradle.properties` (بره المشروع، فلا تُرفع على GitHub):

```properties
SUPABASE_URL=https://YOUR_PROJECT_REF.supabase.co
SUPABASE_ANON_KEY=YOUR_ANON_KEY
```

أو مرّرها في الأمر نفسه:

```bash
gradle assembleDebug -PSUPABASE_URL=https://YOUR_PROJECT_REF.supabase.co -PSUPABASE_ANON_KEY=YOUR_ANON_KEY
```

**ب) متغيرات بيئة** بنفس الأسماء (`SUPABASE_URL` / `SUPABASE_ANON_KEY`) —
وهي الطريقة المستخدمة في GitHub Actions (أسفل).

لو القيمتين فاضيين، التطبيق يبني ويشتغل عادي على البيانات المحلية،
وهتلاقي في الرئيسية سطر «وضع محلي» بيقولك إنه غير متصل.

---

## بناء الـ APK على GitHub Actions

الملف `.github/workflows/build-apk.yml` جاهز:

1. ارفع المشروع على مستودع GitHub (push) — لم يتم رفع أي شيء من هنا،
   الكود جاهز عندك محلياً وانت ترفعه بحسابك.
2. (اختياري لكنه مهم) من إعدادات المستودع:
   **Settings → Secrets and variables → Actions** أضف سرّين:
   `SUPABASE_URL` و `SUPABASE_ANON_KEY`.
3. البناء يشتغل تلقائياً مع كل push على فرع `main`، أو يدوياً من تبويب
   **Actions → Build Debug APK → Run workflow**.
4. خطوات البناء: JDK 17 (Temurin) ← Gradle 8.7 ← `gradle assembleDebug` ←
   رفع الناتج كـ Artifact.
5. النتيجة: من صفحة تشغيل الـ workflow حمّل **pro-store-debug-apk**،
   جواه `app-debug.apk` جاهز للتثبيت على أي موبايل أندرويد
   (قد يحتاج تفعيل «التثبيت من مصادر غير معروفة» — طبيعي لأي متجر خارجي).

### بناء محلي بدل GitHub

```bash
gradle assembleDebug
# الناتج: app/build/outputs/apk/debug/app-debug.apk
```

> ملحوظة: مجلد المشروع فيه `gradle-wrapper.properties` بإصدار 8.7 لكن من غير
> ملف `gradle-wrapper.jar` الثنائي؛ أول مرة تفتح المشروع في Android Studio
> هيولّده تلقائياً، و GitHub Actions يستخدم Gradle المثبّت مباشرة فلا يحتاجه.

---

## خطوات تالية مقترحة

1. **اربط Supabase** وشغّل الـ SQL، ثم املأ `download_url` بروابط APK حقيقية
   لألعابك (من Storage bucket `app-files` أو أي استضافة).
2. **ارفع المشروع على GitHub** وفعّل الـ workflow، وحمّل أول APK وجرّبه على موبايلك.
3. **حسابات وتسجيل دخول:** فعّل Supabase Auth واربط النشر والتقييم بمستخدمين
   حقيقيين، وشدّد سياسات RLS (النشر للمسجلين فقط) قبل أي إطلاق عام.
4. **صور حقيقية:** استبدل الأيقونات المتدرجة ولقطات الشاشة النائبة بصور ألعابك.
5. **نسخة Release موقعة:** أنشئ keystore وفعّل التوقيع و `isMinifyEnabled`
   قبل التوزيع الواسع، وفكّر في نسخة AAB لو هتنشر على متجر رسمي لاحقاً.
6. **عدّاد تحميلات حقيقي:** زوّد عدّاد `downloads` عند كل تحميل (دالة/Trigger في Supabase).

## حدود النسخة الحالية

- التقييمات والنشر المحلي (من غير Supabase) يعيشوا في ذاكرة الجلسة فقط.
- متوسط التقييم في Supabase بيتحدّث بدالة `refresh_app_rating` يدوياً
  (موجودة في ملف الـ SQL) لحد ما تربطها بـ Trigger.
- لا يوجد تسجيل دخول أو لوحة تحكم مشرف داخل التطبيق بعد — الإدارة من
  لوحة Supabase مباشرة.
- لم يتم بناء الـ APK هنا (لا توجد Java/Android SDK في بيئة الإعداد)؛
  التحقق الفعلي من البناء يتم من أول تشغيل لـ GitHub Actions.
