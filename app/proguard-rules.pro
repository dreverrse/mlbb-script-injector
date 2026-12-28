# Shizuku: the user service is loaded by class name through reflection from the
# Shizuku process, so it must survive R8 untouched.
-keep class com.dreverrse.shurascript.FileService { *; }
-keep interface com.dreverrse.shurascript.IFileService { *; }
-keep class com.dreverrse.shurascript.IFileService$Stub { *; }
-keep class dev.rikka.shizuku.** { *; }

# org.json is part of the platform; nothing to keep, but kotlinx metadata warnings stay quiet.
-dontwarn org.json.**
-dontwarn kotlinx.**
