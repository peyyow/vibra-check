# Panduan deployment VibraCheck ke GitHub

Panduan ini menggunakan GitHub-hosted runner untuk build APK Android tanpa Android Studio. Tidak memerlukan akun Google Play, server hosting, atau personal access token. Build menghasilkan APK debug untuk proyek akademik, bukan distribusi produksi.

## A. Upload source code (pilih satu metode)

### A1. Browser saja — tanpa Git atau Android Studio

1. Login ke GitHub, buka <https://github.com/new>.
2. Isi Repository name `VibraCheck`; pilih Public jika ingin APK dapat diunduh oleh penguji tanpa akses khusus, atau Private jika ingin membatasi akses. Jangan pilih inisialisasi README, .gitignore, atau license. Klik Create repository.
3. Ekstrak paket ZIP ke folder baru. Buka folder yang langsung berisi `app`, `docs`, `tests`, `build.gradle`, `settings.gradle`, dan `README.md`.
4. Di halaman repo kosong, klik **uploading an existing file**. Jika repo sudah memiliki commit, buka **Code → Add file → Upload files**.
5. Seret file dan folder hasil ekstraksi ke halaman upload (bukan file ZIP, bukan folder induk). Pastikan struktur `app/src/main/...` dipertahankan. Commit ke `main` dengan pesan `Initial commit: VibraCheck Android`.
6. Cek bahwa `.github/workflows/build.yml` berada pada root repo. Jika folder tersembunyi tidak ikut diunggah, buka **Add file → Create new file**, masukkan nama `.github/workflows/build.yml`, lalu salin seluruh isi workflow dari paket. Commit ke `main`. Lakukan hal yang sama untuk `.gitignore` jika belum ada.
7. Periksa halaman Code: README seharusnya tampil otomatis dan `settings.gradle` harus berada di root, bukan di subfolder tambahan.

### A2. GitHub Desktop — alternatif yang lebih andal untuk folder bertingkat

1. Instal <https://desktop.github.com/> dan login.
2. Buat repo kosong di GitHub seperti A1, kemudian clone melalui **Code → Open with GitHub Desktop**.
3. Salin seluruh isi paket yang diekstrak ke folder clone (termasuk `.github` dan `.gitignore`). Jangan menghapus folder `.git`.
4. Di GitHub Desktop, isi Summary, klik **Commit to main**, lalu **Push origin** (atau **Publish branch** bila belum tersedia di remote).
5. Buka repo GitHub dan pastikan struktur root benar.

### A3. Git CLI — paling mudah untuk pembaruan rutin

Instal Git bila belum tersedia. Gunakan terminal dari folder hasil ekstraksi, bukan dari folder induk. Buat repo kosong terlebih dahulu seperti A1.

```bash
git init
git add .
git commit -m "Initial commit: VibraCheck Android"
git branch -M main
git remote add origin https://github.com/USERNAME/VibraCheck.git
git push -u origin main
```

Ganti `USERNAME`. Jika Git meminta identitas, konfigurasi `git config user.name "Nama Anda"` dan `git config user.email "email-anda"` (gunakan alamat no-reply GitHub bila ingin menjaga privasi), lalu ulangi commit. Autentikasi melalui Git Credential Manager/CLI atau metode GitHub resmi; password akun GitHub biasa tidak dapat digunakan sebagai password Git HTTPS.

## B. Build APK dan download

1. Buka tab **Actions**. Push ke branch `main`/`master` memicu build otomatis. Jika tidak muncul, cek file workflow dan pengaturan Actions. Untuk build ulang: pilih **Build VibraCheck APK → Run workflow → main → Run workflow**. Workflow manual harus sudah ada pada default branch.
2. Buka run terbaru. Job `build` harus melewati Checkout, Setup JDK/Gradle/SDK, Test DSP algorithms, Build debug APK, Prepare and verify APK, dan Upload build artifacts.
3. Jika seluruh langkah sukses, gulir ke **Artifacts** pada halaman ringkasan run. Unduh `VibraCheck-APK` dan ekstrak.
4. Paket artifact berisi `VibraCheck.apk`, `SHA256SUMS.txt`, dan `dsp-test-results.txt`. APK sudah ditandatangani dengan debug key oleh Gradle. Workflow memverifikasi signature, bukan menguji aplikasi di Android.
5. Opsional: di PowerShell, jalankan `Get-FileHash .\VibraCheck.apk -Algorithm SHA256` dari folder artifact. Bandingkan nilai hash dengan `SHA256SUMS.txt` (huruf besar/kecil tidak penting).
6. Pindahkan APK ke smartphone Android 7.0 atau lebih baru, buka file dengan File Manager, dan berikan izin instalasi dari sumber tersebut jika Android meminta. Nonaktifkan izin setelah selesai. Pada perangkat yang dikelola institusi, sideloading mungkin diblokir kebijakan perangkat.
7. Buka aplikasi, uji **Coba sinyal simulasi** (puncak sekitar 25 Hz dan RMS sekitar 0,608 m/s², dapat berbeda sedikit karena noise simulasi), lalu uji sensor, ekspor CSV, dan riwayat. Lakukan pengukuran fisik dengan prosedur aman yang dijelaskan di README.

## C. Publikasi APK di Releases (opsional)

### C1. Otomatis melalui Git tag

Setelah APK branch main lulus build dan pengujian perangkat, buat tag pada commit yang sudah diuji. Contoh:

```bash
git tag -a v1.0.0 -m "VibraCheck 1.0.0 academic preview"
git push origin v1.0.0
```

Workflow build akan dijalankan ulang. Job `publish` mengambil artifact, memverifikasi checksum, dan membuat pre-release pada tag tersebut dengan APK, checksum, dan laporan pengujian. Tidak perlu token pribadi: `GITHUB_TOKEN` tersedia otomatis dengan izin `contents: write` pada job publish. Kebijakan organisasi dapat membatasi izin ini.

Jika tag tersebut sudah mempunyai release, job publikasi tidak menimpa release lama dan dapat gagal. Jangan membuat ulang tag rilis; untuk perubahan source gunakan versi/tag baru. Bila hanya publikasi gagal, unduh artifact dari run yang sama dan lampirkan manual ke release yang benar.

### C2. Manual melalui browser

1. Selesaikan build pada branch main dan unduh artifact.
2. Di halaman repo, buka **Releases → Draft a new release** (atau **Create a new release**).
3. Pilih/buat tag `preview-1.0.0` pada commit yang sesuai dengan APK yang diuji. Tag tanpa awalan `v` dipakai agar workflow publikasi otomatis tidak ikut berjalan.
4. Isi title `VibraCheck 1.0.0 - Academic Preview`. Catat bahwa ini debug APK, status validasi fisik, dan commit sumber.
5. Lampirkan `VibraCheck.apk`, `SHA256SUMS.txt`, dan `dsp-test-results.txt` pada release. Centang **Set as a pre-release**, klik Publish release.
6. Bagikan link halaman release kepada penguji. Repo private memerlukan akses; public dapat diunduh tanpa akses khusus pada repo.

Artifact Actions dibatasi masa retensi (dalam workflow 30 hari). Release asset bukan artifact sementara, sehingga lebih cocok untuk distribusi tugas.

## D. Pembaruan versi

Perbarui `versionCode` dan `versionName` di `app/build.gradle` sebelum commit versi baru. Misalnya versi berikutnya: `versionCode 2; versionName '1.1'`. Commit/push, cek build, uji perangkat, lalu buat tag baru (mis. `v1.1.0`).

**Catatan signing:** debug key dari runner baru dapat berbeda. Android hanya mengizinkan update dengan application ID dan penandatangan yang kompatibel. Jika muncul konflik tanda tangan, ekspor data penting terlebih dahulu dan uninstall APK lama sebelum instalasi baru. Uninstall menghapus data referensi/riwayat lokal. Untuk produk yang ingin mendukung update permanen, buat keystore release milik sendiri, simpan secara aman, dan integrasikan signing melalui GitHub Actions secrets. Jangan commit keystore/password. Paket ini sengaja tidak menyertakan signing produksi.

## E. Troubleshooting

| Masalah | Pemeriksaan / solusi |
| --- | --- |
| Actions tidak muncul | Pastikan `.github/workflows/build.yml` berada di root repo dan sudah di-commit ke default branch. Periksa Settings → Actions → General. |
| `Run workflow` tidak muncul | Pastikan workflow memiliki `workflow_dispatch` dan ada di default branch. Anda memerlukan akses tulis untuk menjalankan manual. |
| Build gagal menemukan `settings.gradle` | Upload ulang isi folder proyek ke root, bukan folder induk. |
| Setup SDK / Gradle gagal | Buka log langkah yang gagal; cek ketersediaan package SDK dan koneksi runner. Versi proyek: AGP 8.7.3, Gradle 8.9, JDK 17, SDK 35. |
| DSP test gagal | Periksa log `Test DSP algorithms`; build sengaja dihentikan agar APK tidak dibagikan jika tes gagal. |
| Tidak ada artifact | Pastikan job build berhasil; artifact dapat kedaluwarsa atau terhapus. Jalankan workflow ulang. |
| Publish gagal dengan 403 | Cek izin GitHub Actions serta aturan organisasi/tag. Gunakan publikasi manual bila perlu. |
| Publish gagal karena release sudah ada | Gunakan tag baru untuk versi baru atau lampirkan artifact yang sesuai ke release lama secara manual. |
| Android menolak update | Kemungkinan debug key berbeda. Ekspor data penting, uninstall versi lama, instal APK baru. |
| Android tidak dapat menginstal APK | Pastikan file sudah diekstrak (bukan ZIP), kompatibel Android API 24+, unduhan utuh, dan izin instalasi tersedia. |
| Sensor tidak bekerja / data ditolak | Pastikan sensor tersedia dan aplikasi tetap aktif. Periksa sampling, jitter, posisi, durasi dan clipping. |

## F. Checklist sebelum pengumpulan

- [ ] Root repo berisi source code lengkap, README dan workflow.
- [ ] Actions build berhasil dan 19 pemeriksaan DSP lulus.
- [ ] Signature APK terverifikasi dan checksum cocok.
- [ ] APK berhasil dipasang dan aplikasi dibuka pada smartphone.
- [ ] Mode simulasi, sensor, baseline, grafik dan ekspor CSV diuji.
- [ ] Release APK tersedia atau link artifact masih aktif.
- [ ] Batasan metode dan hasil validasi fisik dicantumkan secara jujur.

## Dokumentasi resmi

- [Adding locally hosted code to GitHub](https://docs.github.com/en/migrations/importing-source-code/using-the-command-line-to-import-source-code/adding-locally-hosted-code-to-github)
- [Downloading workflow artifacts](https://docs.github.com/en/actions/how-tos/manage-workflow-runs/download-workflow-artifacts)
- [Managing releases](https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository)
- [Android Gradle Plugin 8.7 release notes](https://developer.android.com/build/releases/agp-8-7-0-release-notes)

## Pembaruan dari versi 1.0 ke 1.1

Gunakan clone repositori yang sudah ada, salin isi paket baru ke root clone dan pertahankan `.git`. Commit dan push ke branch `main`. Workflow paket ini sudah memuat perbaikan `packages: platform-tools`. Setelah build sukses, uji APK di perangkat; buat tag `v1.1.0` untuk rilis otomatis atau unggah APK dari artifact secara manual menggunakan tag `preview-1.1.0`. Perhatikan tanda tangan debug dapat berbeda; ekspor data penting sebelum uninstall karena data lokal akan hilang.
