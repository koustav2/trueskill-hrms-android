# ─────────────────────────────────────────────────────────────
# TrueSkill HRMS — R8 / ProGuard rules for the minified release build.
# Without these, R8 strips/obfuscates Retrofit interfaces, serializers and
# Hilt-generated code, which crashes the release APK at runtime.
# ─────────────────────────────────────────────────────────────

# ---- Kotlin / coroutines ----
-keepclassmembers class kotlin.Metadata { *; }
-dontwarn kotlinx.coroutines.**

# ---- kotlinx.serialization ----
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keep,includedescriptorclasses class com.trueskill.hrms.**$$serializer { *; }
-keepclassmembers class com.trueskill.hrms.** {
    *** Companion;
}
-keepclasseswithmembers class com.trueskill.hrms.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep @kotlinx.serialization.Serializable class com.trueskill.hrms.** { *; }

# ---- Retrofit ----
-keepattributes Signature, Exceptions, *Annotation*, InnerClasses, EnclosingMethod
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep,allowobfuscation interface com.trueskill.hrms.** { @retrofit2.http.* <methods>; }
-dontwarn retrofit2.**
-dontwarn javax.annotation.**

# ---- OkHttp / Okio ----
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**

# ---- Hilt / Dagger ----
-dontwarn com.google.errorprone.annotations.**
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends androidx.lifecycle.ViewModel { <init>(...); }

# ---- Coil ----
-dontwarn coil.**

# ---- Compose ----
-dontwarn androidx.compose.**
