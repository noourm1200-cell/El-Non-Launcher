# Keep Launcher services and models
-keep class com.elnon.launcher.service.** { *; }
-keep class com.elnon.launcher.data.NotificationBadgeService { *; }
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Safe reflection keep for StatusBarManager expandNotificationsPanel fallback
-dontwarn android.app.StatusBarManager
