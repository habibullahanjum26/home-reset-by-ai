# Home Reset R8 / ProGuard rules for safe, compact release builds
-keep class com.example.data.local.** { *; }
-keep class com.example.model.** { *; }
-keepclassmembers enum com.example.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
