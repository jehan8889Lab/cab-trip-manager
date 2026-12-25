# Room entities, DAOs, and generated database classes
-keep class com.cabtrip.manager.data.local.entity.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-dontwarn androidx.room.paging.**

# WorkManager workers instantiated by reflection
-keep class com.cabtrip.manager.worker.** { *; }

# Biometric & Fragment
-dontwarn androidx.biometric.**
