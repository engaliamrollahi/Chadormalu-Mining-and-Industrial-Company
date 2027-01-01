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

# Firebase / App Check / reCAPTCHA / Google Play Core / Credential Manager / ML Kit safety
-keep class com.google.firebase.appcheck.** { *; }
-dontwarn com.google.firebase.appcheck.**
-keep class com.google.android.recaptcha.** { *; }
-dontwarn com.google.android.recaptcha.**
-keep class com.google.android.play.core.** { *; }
-dontwarn com.google.android.play.core.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn org.checkerframework.**
-dontwarn okhttp3.**
-dontwarn okio.**

# Unity as a Library (safe when :unityLibrary is not yet linked)
-keep class com.unity3d.player.** { *; }
-dontwarn com.unity3d.player.**
-keep class com.example.walkthrough.bridge.UnityBridgeCallback {
    public static void onUnityEvent(java.lang.String);
}
-keepclassmembers class com.example.walkthrough.bridge.**$$serializer { *; }
-keepclasseswithmembers class com.example.walkthrough.bridge.** {
    kotlinx.serialization.KSerializer serializer(...);
}

