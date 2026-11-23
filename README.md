# ODHÈNG ExamBro v1.1 (Android APK via GitHub Actions)

Aplikasi Exam Browser Android resmi untuk **ODHÈNG CBT** (`index.html`) tanpa perlu menginstal Android Studio.

**Pengembang Aplikasi :** Yoyon Sugiyono, S.Pd., M.Pd., Gr. (Kepala UPTD SDN Margantoko 2)

## Cara Build APK di GitHub (Gratis)
1. Buat repositori baru di GitHub (misal `odheng-exambro`), atau perbarui file di repositori yang sudah ada.
2. Ekstrak file ZIP ini dan unggah seluruh isi folder (termasuk folder `.github`) ke repositori GitHub Anda.
3. (Opsional) Jika URL `index.html` ODHÈNG Anda berbeda dari `https://odheng-8ad21.firebaseapp.com/index.html`, edit file `app/src/main/java/com/odheng/exambro/MainActivity.kt` langsung di GitHub (ubah `EXAM_URL` dan `EXIT_PIN`).
4. Buka tab **Actions** di GitHub → pilih workflow **Build ODHENG ExamBro APK** → klik **Run workflow**.
5. Tunggu ~2–3 menit hingga centang hijau, lalu unduh **ODHENG-ExamBro-APK** di bagian **Artifacts** paling bawah.
6. Ekstrak file `.zip` hasil unduhan dan bagikan `ODHENG-ExamBro.apk` ke HP/Chromebook siswa.
