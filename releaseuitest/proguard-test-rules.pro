# Rules for the androidTest APK. It is minified when testing a minified build.
# AndroidX test libraries reference compile-time-only errorprone annotations that are not on the classpath.
-dontwarn com.google.errorprone.annotations.**

# AndroidJUnitRunner loads androidx.tracing.Trace at startup. Without this rule R8 strips it
# from the minified test APK and the runner fails with NoClassDefFoundError.
-keep class androidx.tracing.** { *; }
