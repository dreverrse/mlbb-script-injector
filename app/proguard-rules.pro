# Shizuku: the user service is loaded by class name through reflection from the
# Shizuku process, so it must survive R8 untouched.
-keep class com.dreverrse.shurascript.FileService { *; }
-keep interface com.dreverrse.shurascript.IFileService { *; }
-keep class com.dreverrse.shurascript.IFileService$Stub { *; }
-keep class dev.rikka.shizuku.** { *; }

# The agy UI may not call every ShuraApi method yet; keep the backend contract surface intact
# through R8 so replaceSlots/replace/restoreHero/activeReplacements stay callable.
-keep class com.dreverrse.shurascript.ShuraApi { *; }
-keep class com.dreverrse.shurascript.Shura { *; }
-keep class com.dreverrse.shurascript.HeroReplaceSlot { *; }
-keep class com.dreverrse.shurascript.SkinScript { *; }
-keep class com.dreverrse.shurascript.SkinSlots { *; }
# The safety layer's public API (scan/banRisk/advice + Report/Risk/Finding) is consumed by the UI.
-keep class com.dreverrse.shurascript.ScriptSafety { *; }
-keep class com.dreverrse.shurascript.ScriptSafety$* { *; }

# org.json is part of the platform; nothing to keep, but kotlinx metadata warnings stay quiet.
-dontwarn org.json.**
-dontwarn kotlinx.**
