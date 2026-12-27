# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses, Signature
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers enum com.northfield.boothtally.domain.** { *; }
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.boothtally.**$$serializer { *; }
-keepclassmembers class com.northfield.boothtally.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.boothtally.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# AndroidX Credentials & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Firebase AI Logic & Firestore
-keep class com.google.firebase.ai.** { *; }
-keepclassmembers class com.northfield.boothtally.data.sync.** { *; }

# Glance AppWidget
-keep class com.northfield.boothtally.widget.** { *; }
