# Shura Script

Android app for Mobile Legends skin scripts: browse the whole script library, install one into
the game's assets directory through Shizuku, and put the originals back on demand. The APK stays
**under 50 MB** because only the catalog ships inside it — the archives are fetched on demand.

Target path (one per installed MLBB package / user):

    /storage/emulated/0/Android/data/com.mobile.legends/files/dragon2017/assets/
    /storage/emulated/0/Android/data/com.mobilelegends.mi/files/dragon2017/assets/

## Cara pakai

1. Pasang **Shizuku** (Play Store / GitHub RikkaApps), aktifkan lewat wireless debugging
   atau ADB: `adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh`.
2. Buka app → **Izin** → izinkan Shizuku.
3. Tab **Pilihan** berisi satu script terbaik per hero; tab **Semua** berisi seluruh katalog
   (843 script, 107 hero). Pilih → **Install**. Kalau script belum ada di HP, app mengunduh
   bagian arsipnya dulu (rata-rata 10–30 MB), memverifikasi SHA-256, baru menulis ke game.
4. **Import ZIP** / **Folder** untuk script dari luar. Boleh berisi path lengkap
   `Android/data/com.mobile.legends/...`, folder `Art/`/`UI/`/`Audio/`/`Scenes/`, atau file mentah.
5. **Restore** mengembalikan file asli (atau menghapus file tambahan); **Reset game**
   me-restore semua script yang sedang terpasang.
6. Restart MLBB setelah install/restore.

Tanpa Shizuku app tetap bisa melihat katalog dan menyiapkan script, tapi Install/Restore butuh
service Shizuku yang terhubung.

## Kenapa APK-nya kecil

`app/src/main/assets/library/index.json` (~300 KB) mendaftar setiap script beserta satu byte-range
`segment`/`offset`/`length` + `sha256`. Arsip aslinya dipotong menjadi 483 segmen (~17 GB total,
masing-masing ≤ 96 MB) dan dipublikasikan sebagai asset release. Saat Install, app membaca range
yang dibutuhkan lewat HTTP `Range`, memverifikasi hash, lalu mengekstrak — jadi yang diunduh hanya
script yang dipakai.

- Base URL segmen di-set saat build lewat `-PlibraryBase=...` dan tertanam di `BuildConfig.LIBRARY_BASE_URL`;
  nilai cadangan ada di `OtaLibrary.DEFAULT_BASE` (`releases/download/library/`), jadi keduanya
  sama selama segmen tetap dipublikasikan ke release `library`.
- CI gagal kalau APK > 50 MB atau kalau ada `assets/library/*.zip` di dalam APK.
- Cache segmen dibatasi 160 MB dan dibersihkan otomatis (`OtaLibrary.trimCache`).

Regenerate katalog + segmen (butuh hasil crawl droids.id di `~/.hermes/cache/scratch/crawl`):

    python3 scripts/build_segments.py --crawl ~/.hermes/cache/scratch/crawl --out build-lib

Sebagian katalog berasal dari profil **Whale** di sfile.co (653 arsip): diunduh dan diverifikasi
terhadap SHA-256 halaman sfile, empat arsip 7z dipak ulang jadi zip, lalu dipak menjadi segmen
baru mulai `seg_72` tanpa menyentuh segmen lama (lihat `scripts/sfile_import/README.md`).

lalu upload `build-lib/seg_*` ke release dan jalankan workflow dengan `publish_library` bila perlu.

## Build

CI: `.github/workflows/android.yml` — Gradle 8.11.1, AGP 8.7.3, JDK 17, compileSdk 34,
`testDebugUnitTest` + `assembleRelease` (+ R8), APK ditandatangani keystore dari secrets
(`SHURA_KEYSTORE_B64`, `SHURA_KEYSTORE_PASSWORD`, `SHURA_KEY_ALIAS`, `SHURA_KEY_PASSWORD`),
lalu diterbitkan sebagai release GitHub.

Lokal (butuh JDK 17 + Android SDK 34):

    gradle :app:testDebugUnitTest :app:assembleRelease -PlibraryBase=https://host/path/

## Struktur

- `ShuraApi.kt` — satu-satunya permukaan untuk UI: `shelf()`, `catalog()`, `install()`,
  `restore()`, `resetAll()`, `importZip()`, `importFolder()`, status Shizuku.
- `Shura.kt` — composition root (singleton).
- `HeroPriority.kt` — pemilihan satu script terbaik per hero (keluarga Collector/Legend/Epic…)
  + baca katalog dari jaringan bila ada.
- `ScriptStore.kt` — katalog bawaan, ekstraksi on-demand, import ZIP/folder, `BuiltinIndex`.
- `OtaLibrary.kt` — unduh range segmen, verifikasi SHA-256, cache + trim.
- `Installer.kt` — mapping file ke `assets`, backup file asli, tulis lewat Shizuku, manifest
  per script untuk restore, `resetGame`.
- `ScriptLayout.kt` — aritmetika path murni (root konten, prefix, tolak `..`/absolut).
- `ShizukuBridge.kt` + `FileService.kt` + `IFileService.aidl` — user service Shizuku sebagai
  uid shell (satu-satunya cara menulis `Android/data` app lain di Android 11+ tanpa root).
- `MainActivity.kt` — UI Compose demo. **UI produk dibangun agy**; kontraknya ada di
  `docs/BACKEND_CONTRACT.md`, jadi layar ini boleh dihapus/diganti tanpa menyentuh backend.

## Test

    gradle :app:testDebugUnitTest

- `ScriptLayoutTest` — pemetaan path arsip → assets.
- `BuiltinIndexTest` — parsing katalog v3 (segmen, range, fallback).
- `HeroPriorityTest` — aturan pilih-terbaik per hero.
- `CatalogAssetTest` — katalog asli: id unik, range valid, hash ada, ≥ 100 hero,
  ≥ 800 script, tiap segmen ≤ 96 MB.
