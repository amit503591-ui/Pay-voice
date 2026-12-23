# ChimePay ProGuard / R8 keep rules (safe if minifyEnabled is turned on)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep Room database, entities, and DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Keep NotificationListenerService entry point
-keep class com.example.service.UpiNotificationListenerService { *; }
-keep class com.example.ChimePayApp { *; }
