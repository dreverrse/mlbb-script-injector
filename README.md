# MLBB Script Injector

Android app that installs Mobile Legends skin-script folders into the game's assets
directory through Shizuku, and restores the original files on demand.

Target path (one per installed MLBB package / user):

    /storage/emulated/0/Android/data/com.mobile.legends/files/dragon2017/assets/
    /storage/emulated/0/Android/data/com.mobilelegends.mi/files/dragon2017/assets/

## Cara pakai

1. Pasang **Shizuku** (Play Store / GitHub RikkaApps), aktifkan lewat wireless debugging
   atau ADB: `adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh`.
2. Buka app ini → **Minta izin** → izinkan Shizuku.
3. **Import ZIP** (arsip script) atau **Import Folder** (folder hasil ekstrak). Script
   boleh berisi path lengkap `Android/data/com.mobile.legends/...`, folder `Art/`/`UI/`/
   `Audio/`/`Scenes/`, atau file mentah.
4. **Install** → file disalin ke `assets` lewat Shizuku; file asli yang tertimpa
   di-backup dulu ke storage privat app.
5. **Restore** → file asli dikembalikan (atau file tambahan dihapus).
6. Restart MLBB setelah install/restore.

Tanpa Shizuku app tetap bisa import dan menyimpan script, tapi Install/Restore butuh
service Shizuku yang terhubung.

## Build

CI: `.github/workflows/android.yml` — Gradle 8.11.1, AGP 8.7.3, JDK 17, compileSdk 34,
menjalankan `testDebugUnitTest` + `assembleRelease`, menandatangani APK dengan keystore
dari secrets (`MLBB_KEYSTORE_B64`, `MLBB_KEYSTORE_PASSWORD`, `MLBB_KEY_ALIAS`,
`MLBB_KEY_PASSWORD`) lalu menerbitkan release GitHub berisi APK.

Lokal (butuh JDK 17 + Android SDK 34):

    gradle :app:testDebugUnitTest :app:assembleRelease

## Struktur

- `ScriptLayout.kt` — aritmetika path murni: cari root konten script, buang prefix,
  tolak path `..`/absolut.
- `ScriptStore.kt` — import ZIP/folder ke storage privat, daftar script.
- `Installer.kt` — mapping file ke `assets`, backup file asli, tulis lewat Shizuku,
  manifest per script untuk restore.
- `ShizukuBridge.kt` + `FileService.kt` + `IFileService.aidl` — user service Shizuku
  yang berjalan sebagai uid shell (satu-satunya cara menulis `Android/data` orang lain
  di Android 11+ tanpa root).
- `MainActivity.kt` — UI Compose.
