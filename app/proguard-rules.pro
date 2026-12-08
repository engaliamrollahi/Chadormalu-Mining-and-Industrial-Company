# Project R8 / ProGuard rules for release shrinking & Google Play delta optimization

# Preserve stack trace metadata cleanly
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Kotlinx Serialization & Type-Safe Navigation Routes
-keepattributes RuntimeVisibleAnnotations
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.example.navigation.**$$serializer { *; }
-keepclassmembers class com.example.navigation.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.navigation.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Firebase / Google Play Core / Credential Manager / ML Kit safety
-keep class com.google.android.play.core.** { *; }
-dontwarn com.google.android.play.core.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn org.checkerframework.**
-dontwarn okhttp3.**
-dontwarn okio.**
