# CLEAN Lift release (R8) rules. Library consumer rules (Room, AndroidX, Compose)
# are applied automatically; these lines restate what the database needs so a
# shrunk build can never fail to open existing data.

# Room finds the generated WorkoutDatabase_Impl by class name and constructs it
# reflectively.
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class dev.clean.lift.data.WorkoutDatabase_Impl { *; }

# Stored enum names (units, protocols, equipment) are read back with valueOf().
# Keep the enum entries so persisted strings and backups always resolve.
-keepclassmembers enum dev.clean.lift.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    <fields>;
}

# Readable crash traces for local debugging; no mapping upload exists.
-keepattributes SourceFile,LineNumberTable
