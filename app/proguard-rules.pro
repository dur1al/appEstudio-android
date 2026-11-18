# Entidades Room, DTOs de contenido (kotlinx.serialization) y modelos de dominio
-keep class com.dur1al.appestudio.data.local.** { *; }
-keep class com.dur1al.appestudio.data.content.** { *; }
-keep class com.dur1al.appestudio.domain.model.** { *; }

# Keep Navigation Routes
-keep class com.dur1al.appestudio.ui.navigation.** { *; }

# Room Rules
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

-keepattributes Signature

# Kotlinx Serialization Rules
-keepattributes *Annotation*, InnerClasses, EnclosingMethod
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
    @kotlinx.serialization.Serializable <fields>;
}
-keepclassmembers class * {
    *** Companion;
    *** $serializer;
}
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}

# Hilt Rules
-keepclassmembers class * {
    @dagger.hilt.android.lifecycle.HiltViewModel <init>(...);
}
