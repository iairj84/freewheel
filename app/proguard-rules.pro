# ADB + TLS stack is reflection-heavy: keep BouncyCastle, Kadb and the
# JCE provider plumbing intact so release builds behave like debug builds.
-keep class org.bouncycastle.** { *; }
-dontwarn org.bouncycastle.**

-keep class com.flyfishxu.kadb.** { *; }
-dontwarn com.flyfishxu.**

-keep class com.flyfishxu.kadbmdns.** { *; }
-keep class javax.jmdns.** { *; }
-dontwarn javax.jmdns.**

-keep class okio.** { *; }
-dontwarn okio.**

-keep class javax.naming.** { *; }
-dontwarn javax.naming.**

-keep class org.slf4j.** { *; }
-dontwarn org.slf4j.**

-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*
-keepclassmembers class * implements java.io.Serializable { *; }

# ServiceLoader entry points (JCE providers, mDNS providers).
-keep,allowobfuscation @interface java.lang.FunctionalInterface
-keepnames class * implements java.security.Provider
