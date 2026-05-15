# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep Room entities
-keep class com.nammaraste.reporter.data.model.** { *; }

# Keep ViewBinding generated classes
-keep class com.nammaraste.reporter.databinding.** { *; }
