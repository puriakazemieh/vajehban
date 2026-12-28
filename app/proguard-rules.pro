# Keep Kotlin Serialization generated classes
-keepattributes *Annotation*, InnerClasses, Signature
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.kazemieh.vajehban.**$$serializer { *; }
-keepclassmembers class com.kazemieh.vajehban.** {
    *** Companion;
}

# Keep SQLDelight schema and generated drivers
-keep class app.cash.sqldelight.** { *; }
-keep class com.kazemieh.vajehban.database.** { *; }

# Keep Ktor client / coroutines / Kermit logging
-dontwarn io.ktor.**
-dontwarn org.slf4j.**
-keep class io.ktor.client.engine.** { *; }
-keep class co.touchlab.kermit.** { *; }

# Keep Koin DI definitions
-keep class org.koin.** { *; }
