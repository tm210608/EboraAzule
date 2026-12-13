# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Stack traces legibles para Google Play Console (junto con mapping.txt)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# kotlinx.serialization — DTOs remotos y rutas Navigation 3 Type-Safe
-keepattributes *Annotation*,InnerClasses
-keep,includedescriptorclasses class com.talaveracity.app.data.remote.**$$serializer { *; }
-keepclassmembers class com.talaveracity.app.data.remote.** {
    *** Companion;
}
-keep,includedescriptorclasses class com.talaveracity.app.navigation.Route**$$serializer { *; }
-keepclassmembers class com.talaveracity.app.navigation.Route** {
    *** Companion;
}

# osmdroid — componentes y configuración cartográfica
-keep class org.osmdroid.** { *; }
-dontwarn org.osmdroid.**
