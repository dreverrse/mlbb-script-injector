# Import sfile.co (profil Whale)

Sumber: `https://sfile.co/user/7939701774762375` — 653 arsip zip, ~14,5 GB.
Semua entry masuk ke katalog sebagai `replaces: "basic"`; katalog hanya metadata,
arsipnya tetap di segmen release `library`.

Semua skrip membaca/menulis data kerja di direktori tempat dia dijalankan
(`files.json`, `zips/`, `meta/`, `out/`), bukan di dalam repo.

## Urutan

1. `scrape.py <user-id> <tujuan>` — daftar file dari halaman `/user/<id>/files`
   (`?page=N`), disimpan ke `files.json` berisi `short`, `title`, `size`.
2. `dl.py [workers]` — unduh setiap `https://sfile.co/<short>`:
   halaman file → halaman tunggu (butuh cookie jar sendiri per worker) → URL CDN
   `downloadNNNN.sfile.co/...?k=` → verifikasi SHA-256 dari JSON-LD halaman →
   `zips/<short>.zip` + `meta/<short>.json` (judul, hash, daftar entry). Bisa diulang:
   progres dicatat di `state.json`, jadi file yang sudah `done`/`cached` dilewati.
3. `repack7z.py <short> ...` — empat unggahan Whale ternyata 7z (Lylia Neobeast x3,
   Argus Star Wars Elite). App mengekstrak dengan `java.util.zip`, jadi arsip 7z
   dibongkar lalu dipak ulang jadi zip dengan path yang sama; hash 7z asli dicatat di
   `meta` (`repacked_from_7z_sha256`). Butuh `py7zr` + dependensinya.
4. `parse.py` — cek pemetaan judul → hero (dipakai `build_catalog.py`). Judul salah ketik
   diperbaiki lewat `ALIASES` (mis. Xaiver → Xavier); nama hero disamakan dengan katalog
   bawaan lewat `CANON` (`Lapu Lapu` → `Lapu`, `Popol Kupa` → `Popol`, `Yu Zhong` → `Yuzhong`)
   supaya tidak ada dua grup untuk satu hero. Hero yang belum dikenal dilaporkan.
5. `build_catalog.py` — pak arsip ke segmen baru mulai `max+1` (segmen lama tidak
   disentuh), filter ekstensi berbahaya, tolak `../` dan path absolut, lalu tulis
   `out/index.json` + `out/seg_NN`. Arsip > 44 MB dapat segmen sendiri (maks 96 MB).
   File sampah dari Windows (`desktop.ini`, `._*`, `.bak`) tidak menolak arsip —
   `ScriptSafety` yang menyaring saat install.
6. `validate.py` — cek id unik, segmen terdeklarasi, range pas, sha256 byte di disk cocok,
   `replaces == basic`, batas ukuran. Jalankan sebelum unggah.
7. `upload.py [workers]` — unggah `out/seg_*` ke release `library` dengan
   `gh release upload --clobber`, resumable lewat `uploaded.json`. Jalankan dari repo
   (`cwd` harus repo git).

8. `verify_upload.py` — setelah unggah: semua segmen baru ada di release dengan ukuran yang
   cocok, dan beberapa arsip diambil ulang lewat HTTP `Range` (seperti app) lalu SHA-256-nya
   dibandingkan dengan katalog.
9. `structure_check.py` — laporan cepat: root terdeteksi tiap arsip (pola `ScriptLayout`) dan
   ada tidaknya arsip yang root-nya aneh.

Setelah selesai: salin `out/index.json` ke `app/src/main/assets/library/index.json`,
unggah juga `out/index.json` ke release `library`, jalankan `validate.py` + test unit, commit.

## Catatan

- Halaman tunggu sfile memberi URL CDN lewat JS inline; `urllib` + cookie jar cukup,
  tidak perlu browser.
- `downloadNNNN.sfile.co` mendukung `accept-ranges: bytes`, tapi arsip diunduh utuh
  karena hash diverifikasi atas file penuh.
- Segmen 60–88 MB tetap sah: batas di CI dan `CatalogAssetTest` dinaikkan ke 96 MB.
- Di repo ini, `REPO` di skrip mengikuti lokasi repo kecuali `SHURA_REPO` di-set.
