# Shura Script

Android app for Mobile Legends skin scripts: the app ships with a script library already
inside it, installs a script's files into the game's assets directory through Shizuku, and
puts the original files back on demand. Importing your own ZIP/folder still works.

Target path (one per installed MLBB package / user):

    /storage/emulated/0/Android/data/com.mobile.legends/files/dragon2017/assets/
    /storage/emulated/0/Android/data/com.mobilelegends.mi/files/dragon2017/assets/

## Cara pakai

1. Pasang **Shizuku** (Play Store / GitHub RikkaApps), aktifkan lewat wireless debugging
   atau ADB: `adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh`.
2. Buka app → **Minta izin** → izinkan Shizuku.
3. Pilih script dari daftar (pakai kolom cari untuk nama hero) → **Install**. Script
   bawaan diekstrak ke storage privat app saat pertama kali dipakai.
4. **Import ZIP** / **Import Folder** kalau mau menambah script dari luar. Script boleh
   berisi path lengkap `Android/data/com.mobile.legends/...`, folder `Art/`/`UI/`/`Audio/`/
   `Scenes/`, atau file mentah.
5. **Restore** → file asli dikembalikan (atau file tambahan dihapus).
6. Restart MLBB setelah install/restore.

Tanpa Shizuku app tetap bisa melihat dan menyimpan script, tapi Install/Restore butuh
service Shizuku yang terhubung.

## Library bawaan

`app/src/main/assets/library/index.json` mendaftar script yang ikut di dalam APK, satu
`<id>.zip` per script di folder yang sama. Script tidak diekstrak saat app dipasang — baru
saat di-Install — jadi storage terpakai sebesar script yang benar-benar dipakai.

Karena ukurannya besar (ratusan MB), arsip zip-nya tidak disimpan di git. Arsip itu
menempel sebagai asset release `library-v2` (`shura-library-v2.tar.gz`) dan workflow
mengekstraknya ke `app/src/main/assets/` sebelum build. Tanpa asset tersebut build tetap
jalan, hanya tanpa library bawaan.

Regenerate library (butuh hasil crawl droids.id di `~/.hermes/cache/scratch/crawl`):

    python3 build_library.py <assets-dir> <budget-bytes>

## Build

CI: `.github/workflows/android.yml` — Gradle 8.11.1, AGP 8.7.3, JDK 17, compileSdk 34,
menjalankan `testDebugUnitTest` + `assembleRelease`, menandatangani APK dengan keystore
dari secrets (`SHURA_KEYSTORE_B64`, `SHURA_KEYSTORE_PASSWORD`, `SHURA_KEY_ALIAS`,
`SHURA_KEY_PASSWORD`) lalu menerbitkan release GitHub berisi APK.

Lokal (butuh JDK 17 + Android SDK 34):

    gradle :app:testDebugUnitTest :app:assembleRelease

## Struktur

- `ScriptLayout.kt` — aritmetika path murni: cari root konten script, buang prefix,
  tolak path `..`/absolut.
- `ScriptStore.kt` — daftar library bawaan + import ZIP/folder, ekstraksi script bawaan
  saat dipakai, `BuiltinIndex` untuk membaca `index.json`.
- `Installer.kt` — mapping file ke `assets`, backup file asli, tulis lewat Shizuku,
  manifest per script untuk restore.
- `ShizukuBridge.kt` + `FileService.kt` + `IFileService.aidl` — user service Shizuku
  yang berjalan sebagai uid shell (satu-satunya cara menulis `Android/data` orang lain
  di Android 11+ tanpa root).
- `MainActivity.kt` — UI Compose.
