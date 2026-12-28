# Keep Firestore POJOs & data models for reflection-based deserialization
-keep class com.example.data.** { *; }
-keep class com.example.model.** { *; }
-keep class com.example.player.** { *; }

# Keep nextlib FFmpeg native JNI classes & methods
-keep class io.github.anilbeesetti.nextlib.** { *; }
-keepclasseswithmembernames class io.github.anilbeesetti.nextlib.** {
    native <methods>;
}

# Keep Media3 / ExoPlayer classes instantiated via reflection
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Keep Firebase, Play Services & Credential Manager
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-keep class androidx.credentials.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn org.bouncycastle.**

# Keep Compose / Lifecycle / Coroutines / OkHttp / Coil / Kotlinx
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn coil.**
-dontwarn kotlinx.coroutines.**
-dontwarn javax.annotation.**
-dontwarn io.grpc.**
-keep class io.grpc.** { *; }

# Keep kotlinx.serialization companions if present
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-keepclassmembers class **$$serializer {
    *;
}
