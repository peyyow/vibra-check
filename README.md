# VibraCheck

**Pemantauan getaran mesin berbasis akselerometer smartphone Android.**

![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B-3DDC84)
![Java 17](https://img.shields.io/badge/Java-17-orange)
![Gradle 8.9](https://img.shields.io/badge/Gradle-8.9-02303A)
![Mode offline](https://img.shields.io/badge/Mode-Offline-087F78)
![Version 1.0](https://img.shields.io/badge/Version-1.0-blue)

VibraCheck adalah proyek mata kuliah **Pemrograman untuk Pemecahan Masalah** pada tingkat S1 Teknik Elektro. Aplikasi memanfaatkan sensor akselerometer tiga sumbu pada smartphone untuk mengukur intensitas getaran, menampilkan spektrum frekuensi, dan mendeteksi peningkatan RMS dibandingkan kondisi referensi mesin.

> **Status:** prototipe akademik. Kode dan 19 pengujian numerik tersedia. Build Android melalui GitHub Actions, instalasi, dan akurasi pada perangkat fisik belum diverifikasi saat paket ini disiapkan. Tidak untuk diagnosis kerusakan definitif, penilaian ISO, atau keputusan keselamatan.

## Daftar isi

- [Fitur](#fitur)
- [Metode pengolahan sinyal](#metode-pengolahan-sinyal)
- [Unduh dan instal](#unduh-dan-instal)
- [Cara penggunaan](#cara-penggunaan)
- [Build melalui GitHub Actions](#build-melalui-github-actions)
- [Pengujian](#pengujian)
- [Struktur repositori](#struktur-repositori)
- [Batasan dan validasi](#batasan-dan-validasi)
- [Referensi](#referensi)

## Fitur

- Akuisisi akselerometer X, Y, Z selama sekitar 10 detik setelah stabilisasi 1 detik.
- Estimasi sampling aktual, pemeriksaan jitter, clipping, dan kehilangan sampel.
- RMS resultan dan per sumbu, peak, crest factor, dan frekuensi dominan.
- Grafik sinyal waktu dan spektrum FFT tiga sumbu.
- Referensi per objek berdasarkan median dan Median Absolute Deviation (MAD).
- Mode simulasi sinyal sintetis, riwayat pengukuran lokal, serta ekspor CSV.
- Pemrosesan offline, tanpa izin internet atau lokasi; tidak memerlukan perangkat eksternal untuk demonstrasi dasar.

## Metode pengolahan sinyal

```mermaid
flowchart TD
    A[Akselerometer X Y Z dan timestamp] --> B[Validasi kualitas data]
    B --> C[Interpolasi linear dan pengurangan mean]
    C --> D[RMS, peak, crest factor]
    C --> E[Hann window dan FFT]
    D --> F[Median dan MAD referensi]
    E --> G[Spektrum resultan dan frekuensi dominan]
    F --> H[Hasil dan riwayat]
    G --> H
    H --> I[Ekspor CSV]
```

RMS resultan dihitung setelah pengurangan mean setiap sumbu:

$$a_{RMS}=\sqrt{\frac{1}{N}\sum_{n=0}^{N-1}(a_x'[n]^2+a_y'[n]^2+a_z'[n]^2)}$$

Spektrum dihitung dengan Hann window dan FFT satu sisi pada tiap sumbu, kemudian digabungkan menggunakan norma Euclidean. Frekuensi dominan dicari pada rentang 2 Hz hingga 0,4 kali sampling rate aktual.

Klasifikasi peningkatan getaran menggunakan median referensi $m$ dan MAD:

$$Z=\frac{a_{RMS}-m}{\max(1.4826\,MAD,\;0.05m,\;0.01\;\mathrm{m/s^2})}$$

| Skor Z | Hasil |
| --- | --- |
| Z < 3 | Dalam rentang referensi |
| 3 ≤ Z < 6 | Perubahan terdeteksi |
| Z ≥ 6 | Perubahan besar |

Minimum 5 rekaman referensi diperlukan. Jika median referensi < 0,02 m/s² atau sampling pengukuran berbeda lebih dari 10% dari salah satu referensi, klasifikasi tidak dilakukan. Ambang dan floor tersebut merupakan keputusan desain proyek, bukan kriteria yang sudah divalidasi untuk diagnosis mesin. Lihat [dokumentasi teknis](docs/ALGORITHM.md) untuk detail persamaan, quality control, dan adaptasi penelitian.

## Unduh dan instal

Persyaratan perangkat: Android 7.0 (API 24) atau lebih baru dengan akselerometer.

**Setelah build pertama berhasil:**

1. Buka tab **Actions** pada repositori GitHub.
2. Pilih workflow **Build VibraCheck APK**, lalu pilih run berstatus sukses.
3. Di bagian **Artifacts**, unduh `VibraCheck-APK` (ZIP, memerlukan login dan akses repo).
4. Ekstrak ZIP, lalu pindahkan `VibraCheck.apk` ke smartphone dan buka file APK.
5. Jika Android meminta izin, aktifkan instalasi aplikasi dari sumber tersebut saja. Nonaktifkan kembali setelah selesai.

Jika pemilik repositori sudah memublikasikan versi, APK juga dapat diunduh langsung dari bagian **Releases** → **Assets** → `VibraCheck.apk`. Tidak ada APK yang tersedia sebelum build pertama berhasil.

APK dari workflow adalah **debug APK** yang ditandatangani otomatis untuk demonstrasi, bukan APK produksi. Build pada runner berbeda dapat menggunakan kunci debug berbeda; pembaruan APK mungkin membutuhkan penghapusan versi lama (referensi dan riwayat lokal akan hilang). Ekspor data penting terlebih dahulu. Jangan menggunakan debug signing untuk distribusi produksi.

## Cara penggunaan

1. Masukkan nama mesin dan kondisi operasi, misalnya `Kipas A - kecepatan 1`.
2. Pasang ponsel secara aman pada bagian tetap dengan mesin mati; hindari bagian bergerak, panas, atau bertegangan.
3. Saat mesin berada pada kondisi normal, pilih **Rekam referensi normal** minimal 5 kali (disarankan 15–30 kali).
4. Pilih **Ukur getaran (10 detik)** dengan posisi, orientasi, putaran, beban dan pemasangan yang konsisten.
5. Amati RMS, grafik FFT, frekuensi dominan, serta hasil perbandingan referensi. Ekspor CSV bila perlu.

Mode **Coba sinyal simulasi** dapat digunakan tanpa mesin. Data simulasi tidak masuk referensi atau riwayat pengukuran. CSV berisi data yang telah di-resampling dan dikurangi mean, bukan sampel mentah.

## Build melalui GitHub Actions

```mermaid
flowchart LR
    A[Push main / Run workflow] --> B[Setup Java, Gradle, SDK]
    T[Push tag v1.0.0] --> B
    B --> C[19 pengujian DSP]
    C --> D[assembleDebug]
    D --> E[Verifikasi tanda tangan dan SHA-256]
    E --> F[Upload Actions Artifact]
    F --> G{Tag v*?}
    G -->|Ya| H[GitHub pre-release]
    G -->|Tidak| I[Unduh artifact]
    H --> J[Instal APK]
    I --> J
```

Workflow: [`.github/workflows/build.yml`](.github/workflows/build.yml).

| Komponen | Versi |
| --- | --- |
| Runner | Ubuntu 24.04 |
| JDK | 17 |
| Gradle | 8.9 |
| Android Gradle Plugin | 8.7.3 |
| Compile / target SDK | 35 |
| Build Tools untuk verifikasi | 35.0.0 |
| Minimum SDK | 24 |

### 1. Upload proyek

Buat repositori kosong bernama `VibraCheck` di [GitHub](https://github.com/new), tanpa README, .gitignore, atau lisensi yang dibuat otomatis. Ekstrak ZIP paket proyek, lalu jalankan perintah berikut di terminal pada folder yang berisi `settings.gradle`. Ganti `USERNAME` dengan username GitHub Anda.

```bash
git init
git add .
git commit -m "Initial commit: VibraCheck Android"
git branch -M main
git remote add origin https://github.com/USERNAME/VibraCheck.git
git push -u origin main
```

Alternatif browser: unggah semua file dan folder proyek ke root repo melalui **Add file → Upload files**. Pastikan `.github/workflows/build.yml` ikut terunggah. Jika tidak, buat file tersebut dengan **Add file → Create new file** menggunakan nama path lengkap dan isi workflow dari paket.

### 2. Jalankan build

Push ke `main` atau `master` memicu workflow. Untuk build manual, buka **Actions → Build VibraCheck APK → Run workflow → main → Run workflow**. Jika Actions dinonaktifkan, aktifkan dari **Settings → Actions → General** sesuai kebijakan akun/repo. Tidak diperlukan personal access token atau secret signing untuk debug build.

Workflow menguji DSP, mengompilasi APK, memverifikasi tanda tangan, lalu mengunggah `VibraCheck-APK` dengan tiga file: `VibraCheck.apk`, `SHA256SUMS.txt`, `dsp-test-results.txt`. Artifact disimpan 30 hari (tergantung kebijakan repositori).

### 3. Publikasikan versi (opsional)

Setelah build dan pengujian perangkat berhasil, jalankan:

```bash
git tag -a v1.0.0 -m "VibraCheck 1.0.0 academic preview"
git push origin v1.0.0
```

Push tag `v*` memicu build baru. Job `publish` hanya berjalan jika job build berhasil, dan membuat GitHub **pre-release** dengan APK serta checksum. GitHub menyediakan `GITHUB_TOKEN` otomatis; hanya job publish diberi `contents: write`. Jangan membuat release dengan tag yang sama terlebih dahulu atau mengulang tag yang sudah dipublikasikan. Untuk versi berikutnya, perbarui `versionCode` dan `versionName` di `app/build.gradle`, commit/push, lalu buat tag baru.

Alternatif browser: setelah berhasil mengunduh artifact, buat pre-release melalui **Releases → Draft a new release**, pilih/buat tag versi baru, lampirkan ketiga file hasil build, centang **Set as a pre-release** dan publikasikan. Gunakan tag non-`v*` seperti `preview-1.0.0` untuk cara manual ini agar tidak memicu job publikasi tag otomatis.

### Build lokal (opsional)

Gunakan Android Studio atau JDK 17, Gradle 8.9, Android SDK 35 dan Build Tools 35.0.0. Proyek belum menyertakan Gradle wrapper; gunakan Gradle yang terinstal secara lokal.

```bash
gradle :app:assembleDebug
```

APK lokal: `app/build/outputs/apk/debug/app-debug.apk`.

Lihat [panduan deployment lengkap](docs/DEPLOYMENT.md) untuk langkah browser, GitHub Desktop dan troubleshooting.

## Pengujian

Pengujian numerik DSP menggunakan Java murni, tanpa Android SDK:

```bash
bash tests/run.sh
```

| Parameter sintetis | Nilai teori | Hasil pengujian |
| --- | ---: | ---: |
| Sampling rate | 200 Hz | 200 Hz |
| Frekuensi dominan | 25 Hz | 25 Hz |
| RMS resultan | 0,608276 m/s² | 0,608276 m/s² |
| RMS sumbu Z setelah DC removal | 0,070711 m/s² | 0,070711 m/s² |

19 pemeriksaan numerik lulus. Lihat [hasil pengujian](tests/results.txt). Ini bukan pengujian APK atau validasi sensor fisik.

## Struktur repositori

```text
VibraCheck/
├── .github/workflows/build.yml  # Build dan publikasi APK
├── .gitignore
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/id/vibracheck/app/
│       │   ├── MainActivity.java # UI, sensor, penyimpanan, ekspor
│       │   └── Signal.java       # Algoritma DSP dan klasifikasi
│       └── res/values/styles.xml
├── docs/
│   ├── ALGORITHM.md
│   └── DEPLOYMENT.md
├── tests/
│   ├── SignalTest.java
│   ├── run.sh
│   └── results.txt
├── build.gradle
├── settings.gradle
└── README.md
```

## Batasan dan validasi

Akurasi bergantung pada kualitas sensor MEMS, bandwidth, sampling aktual dan pemasangan. Pengurangan mean hanya menghilangkan gravitasi untuk orientasi tetap. Interpolasi tidak menghilangkan aliasing. Algoritma hanya menandai kenaikan RMS; penurunan RMS atau perubahan spektrum saja tidak diklasifikasikan. Frekuensi dominan tidak selalu sama dengan frekuensi putaran motor. Tidak ada klaim sertifikasi ISO atau diagnosis jenis kerusakan.

Validasi yang direncanakan: perbandingan frekuensi dengan tachometer/sumber getaran yang diketahui, RMS dengan sensor referensi terkalibrasi, uji pengulangan, variasi kondisi operasi yang aman, dan evaluasi false alarm. Lihat [dokumentasi teknis](docs/ALGORITHM.md).

## Referensi

1. Paramo-Balsa et al. (2022). *Measurement of the Speed of Induction Motors Based on Vibration with a Smartphone*. Applied Sciences, 12(7), 3371. [DOI](https://doi.org/10.3390/app12073371).
2. Ginart et al. (2011). *Smart Phone Machinery Vibration Measurement*. IEEE Aerospace Conference. [DOI](https://doi.org/10.1109/AERO.2011.5747577).
3. Harris, F. J. (1978). *On the Use of Windows for Harmonic Analysis with the Discrete Fourier Transform*. Proceedings of the IEEE, 66(1), 51–83. [DOI](https://doi.org/10.1109/PROC.1978.10837).
4. NIST/SEMATECH. [Detection of Outliers](https://itl.nist.gov/div898/handbook/eda/section3/eda35h.htm).
5. Android Developers. [Sensors overview](https://developer.android.com/develop/sensors-and-location/sensors/sensors_overview).

---

Proyek akademik S1 Teknik Elektro — Pemrograman untuk Pemecahan Masalah. Informasi anggota tim dan lisensi dapat ditambahkan oleh pemilik repositori.
