# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# === Jetpack Compose ===
# Keep Compose functions
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}

# Keep generated Compose classes
-keep class androidx.compose.** { *; }
-keep class kotlin.Metadata { *; }

# === Kotlin Coroutines ===
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# === Backdrop Library ===
-keep class com.kyant.backdrop.** { *; }
-keep class com.kyant.shapes.** { *; }

# === Ringtone ===
-keep class android.media.Ringtone { *; }