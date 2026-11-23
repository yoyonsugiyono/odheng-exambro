# ODHÈNG ExamBro Android v1.2 (APK via GitHub Actions)

Aplikasi Exam Browser Android resmi untuk **ODHÈNG CBT** (`https://odheng.pages.dev/`) tanpa perlu menginstal Android Studio.

**Pengembang Aplikasi :** Yoyon Sugiyono, S.Pd., M.Pd., Gr. (Kepala UPTD SDN Margantoko 2)

## Pembaruan v1.2
- **Bilah Atas Kiosk Tipis (44dp):** Menampilkan logo & label **ODHÈNG ExamBro v1.2**, tombol **Muat Ulang** (untuk menyegarkan halaman/pembaruan soal tanpa menghapus draf jawaban), serta tombol **Keluar (PIN)** agar mudah ditutup di HP Android modern berbasis gestur.
- **URL Resmi Terbaru:** Otomatis mengarah ke `https://odheng.pages.dev/` dengan User-Agent `ODHENG-ExamBro/1.2`.
- **Kredit Pengembang & Keamanan Berlapis:** Blokir *screenshot* & rekam layar (`FLAG_SECURE`), *Screen Pinning*, blokir tautan luar, dan PIN Pengawas (`ODH123`).

## Cara Build APK di GitHub (Gratis)
1. Buka repositori `odheng-exambro` Anda di GitHub (atau buat repositori baru).
2. Ekstrak file ZIP ini dan unggah seluruh isi folder (termasuk folder `.github`) ke repositori GitHub Anda.
3. (Opsional) Jika ingin mengubah `EXAM_URL` atau `EXIT_PIN`, edit file `app/src/main/java/com/odheng/exambro/MainActivity.kt` langsung di GitHub.
4. Buka tab **Actions** di GitHub → pilih workflow **Build ODHENG ExamBro APK** → klik **Run workflow**.
5. Tunggu ~2–3 menit hingga centang hijau, lalu unduh **ODHENG-ExamBro-APK** di bagian **Artifacts** paling bawah.
6. Ekstrak file `.zip` hasil unduhan dan bagikan `ODHENG-ExamBro.apk` ke HP/Chromebook siswa (langsung bisa menimpa versi lama tanpa *uninstall*).
