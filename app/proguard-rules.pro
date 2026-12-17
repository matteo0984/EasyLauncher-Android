# Keep EasyLauncher enums (used with Enum.valueOf / .entries) and data models
-keepclassmembers class * extends java.lang.Enum {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep class com.easylauncher.android.data.** { *; }
-keep class com.easylauncher.android.BuildConfig { *; }
