# The engine's bindings call into libhitechcloud_mail_ffi.so through JNA, which finds its classes,
# callbacks and structures by reflection: keep them as they are.
-keep class com.sun.jna.** { *; }
-keep class * implements com.sun.jna.** { *; }
-keep class vn.hitechcloud.mail.core.** { *; }
-dontwarn java.awt.**
