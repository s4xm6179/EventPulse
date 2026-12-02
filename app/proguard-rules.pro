# EventPulse ProGuard / R8 Rules

# Keep Retrofit annotations and interfaces
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes *Annotation*
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Keep Data Transfer Objects (DTOs)
-keepclassmembers class com.saksham.eventpulse.data.remote.dto.** { *; }
-keep class com.saksham.eventpulse.data.remote.dto.** { *; }

# Keep Domain Models
-keepclassmembers class com.saksham.eventpulse.domain.model.** { *; }
-keep class com.saksham.eventpulse.domain.model.** { *; }

# Keep OkHttp
-dontwarn okhttp3.**
-keep class okhttp3.** { *; }
