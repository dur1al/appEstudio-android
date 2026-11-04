# Keep Room Entities, DAOs, Database, and Data Models
-keep class com.dur1al.os10test.data.local.** { *; }
-keep class com.dur1al.os10test.data.model.** { *; }
-keep class com.dur1al.os10test.domain.model.** { *; }

# Keep Navigation Routes
-keep class com.dur1al.os10test.ui.navigation.** { *; }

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
