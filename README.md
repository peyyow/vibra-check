<div align="center">

# VibraCheck

**Analisis getaran mesin portabel berbasis Android**

Ubah smartphone menjadi instrumen pemantauan getaran portabel.<br>
Dikembangkan untuk teknik elektro, pengolahan sinyal, dan eksperimen akademik.

![Versi](https://img.shields.io/badge/Versi-1.1.0-0F766E?style=flat-square)
![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square)
![Gradle](https://img.shields.io/badge/Gradle-8.9-02303A?style=flat-square&logo=gradle)
![DSP](https://img.shields.io/badge/DSP-FFT%20%2F%20RMS-0F766E?style=flat-square)
![Mode](https://img.shields.io/badge/Mode-Luring-64748B?style=flat-square)
![Status](https://img.shields.io/badge/Status-Prototipe%20Akademik-D97706?style=flat-square)

[Unduh](#unduh) · [Fitur](#fitur) · [Panduan Penggunaan](#panduan-penggunaan) · [Kompilasi](#kompilasi-dari-kode-sumber) · [Dokumentasi](#dokumentasi)

</div>

---

## Gambaran Umum

VibraCheck merupakan aplikasi Android untuk pemantauan awal getaran mesin menggunakan akselerometer tiga sumbu bawaan smartphone. Aplikasi mengolah sinyal getaran secara lokal, memvisualisasikan kandungan frekuensinya, dan mengidentifikasi peningkatan getaran terhadap kondisi referensi masing-masing mesin.

Dikembangkan sebagai proyek S1 Teknik Elektro pada mata kuliah **Pemrograman untuk Pemecahan Masalah**, VibraCheck mengintegrasikan akuisisi sensor mobile, pengolahan sinyal digital, dan statistika robust tanpa memerlukan perangkat keras tambahan untuk demonstrasi dasar.

> [!NOTE]
> Prototipe akademik. Laporan pengujian numerik mencatat 33 pemeriksaan berhasil (19 algoritma inti dan 14 analisis tambahan). Kompilasi Android, instalasi, dan validasi pada mesin fisik belum dikonfirmasi secara independen. Aplikasi ini bukan instrumen diagnostik tersertifikasi.

## Fitur

| Kemampuan | Deskripsi |
| :--- | :--- |
| **Akuisisi sensor** | Percepatan tiga sumbu, timestamp, laju sampling aktual, dan pemeriksaan kualitas data |
| **Analisis domain waktu** | RMS resultan dan tiap sumbu, percepatan puncak, serta crest factor |
| **Analisis domain frekuensi** | Jendela Hann, spektrum FFT, dan frekuensi dominan |
| **Pemantauan referensi** | Referensi masing-masing mesin menggunakan median dan MAD |
| **Visualisasi** | Sinyal domain waktu dan spektrum frekuensi |
| **Pengelolaan data** | Riwayat lokal dan ekspor CSV untuk analisis lanjutan |
| **Simulasi** | Empat skenario sintetis: standar, amplitudo meningkat, frekuensi berubah, dan diam |
| **Analisis tambahan** | Kontribusi RMS kuadrat tiap sumbu, skor Z, perubahan RMS, dan daftar hingga lima puncak spektrum |
| **Navigasi** | Empat halaman, pemilihan objek, progress perekaman, pembatalan, dan grafik per sumbu dengan zoom |
| **Tren & riwayat** | Tren 20 pengukuran terbaru, detail ringkasan, dan ekspor riwayat CSV |
| **Pengolahan luring** | Tidak memerlukan internet maupun izin lokasi |

## Unduh

**Persyaratan:** Android 7.0 (API 24) atau lebih baru, dengan sensor akselerometer.

Buka **Releases** pada repositori dan unduh `VibraCheck.apk` dari aset prarilis yang tersedia. Jika belum ada rilis, APK dapat diperoleh melalui **Actions → Build VibraCheck APK → workflow berhasil → Artifacts → VibraCheck-APK** (memerlukan login dan akses repositori).

Ekstrak ZIP artifact jika diperlukan, lalu buka APK pada perangkat Android. Izinkan instalasi dari sumber tersebut jika diminta dan nonaktifkan kembali izin setelah instalasi.

> [!IMPORTANT]
> APK menggunakan tanda tangan debug untuk pengujian akademik. Pembaruan dari build CI yang berbeda mungkin mengharuskan penghapusan versi sebelumnya. Ekspor data pengukuran penting terlebih dahulu.

## Panduan Penggunaan

1. Pada Beranda atau Ukur, pilih **Ganti / tambah objek** dan masukkan nama mesin dan kondisi operasi (misalnya `Kipas A - Kecepatan 1`).
2. Saat mesin dimatikan, tempatkan smartphone dengan aman pada permukaan diam, jauh dari bagian bergerak, panas, atau bertegangan.
3. Pilih **Rekam referensi normal** dan rekam minimal lima pengukuran referensi normal (disarankan 15–30).
4. Ukur getaran selama sekitar 10 detik dengan kecepatan, beban, orientasi, dan pemasangan yang konsisten.
5. Buka **Analisis** untuk meninjau RMS, kontribusi tiap sumbu, spektrum FFT, kualitas akuisisi dan perbandingan referensi. Ekspor CSV jika diperlukan.
6. Buka **Riwayat** untuk melihat tren RMS dan ringkasan pengukuran per objek.

Pada halaman **Ukur**, mode simulasi sinyal sintetis tersedia untuk pengujian tanpa mesin. Rekaman simulasi tidak disimpan dalam riwayat atau referensi pengukuran. CSV sinyal berisi data hasil resampling dan pengurangan rata-rata, bukan sampel sensor mentah. Sinyal lengkap hanya tersedia untuk hasil terakhir dalam sesi; riwayat menyimpan ringkasan, bukan sinyal lengkap. Referensi dan riwayat lama tetap dapat dibaca apabila Android menerima pembaruan tanpa uninstall.

## Antarmuka

VibraCheck 1.1 menggunakan desain native Android yang terinspirasi Material Design: navigasi bawah, kartu berhierarki, warna teal, dan ikon vektor. Tidak ada dependensi UI pihak ketiga.

| Halaman | Fungsi |
| :--- | :--- |
| Beranda | Objek aktif, kesiapan referensi, ringkasan pengukuran terakhir |
| Ukur | Status sensor, timer, jumlah sampel, pembatalan, simulasi |
| Analisis | Metrik, grafik per sumbu, puncak spektrum, kualitas data, ekspor CSV |
| Riwayat | Tren RMS, ringkasan rekaman, ekspor riwayat |

Lihat [catatan perubahan](CHANGELOG.md) untuk detail versi.

## Cara Kerja

```mermaid
flowchart TD
    A[Akselerometer X Y Z dan timestamp] --> B[Pemeriksaan kualitas data]
    B --> C[Resampling linear dan pengurangan rata-rata]
    C --> D[RMS, puncak, crest factor]
    C --> E[Jendela Hann dan FFT]
    D --> F[Median dan MAD referensi]
    E --> G[Spektrum gabungan dan frekuensi dominan]
    F --> H[Hasil dan riwayat]
    G --> H
    H --> I[Ekspor CSV]
```

RMS percepatan dihitung setelah mengurangi rata-rata setiap sumbu:

$$a_{RMS}=\sqrt{\frac{1}{N}\sum_{n=0}^{N-1}(a_x'[n]^2+a_y'[n]^2+a_z'[n]^2)}$$

FFT satu sisi dengan jendela Hann dihitung untuk setiap sumbu dan digabungkan menggunakan norma Euclidean. Frekuensi dominan dicari pada rentang 2 Hz hingga 0,4 kali laju sampling aktual.

Peningkatan getaran dinilai menggunakan median referensi $m$ dan Median Absolute Deviation (MAD):

$$Z=\frac{a_{RMS}-m}{\max(1.4826\,MAD,\;0.05m,\;0.01\;\mathrm{m/s^2})}$$

| Skor | Klasifikasi |
| --- | --- |
| Z < 3 | Dalam rentang referensi |
| 3 ≤ Z < 6 | Perubahan terdeteksi |
| Z ≥ 6 | Perubahan besar |

Klasifikasi memerlukan minimal lima rekaman referensi. Klasifikasi tidak diberikan jika median referensi kurang dari 0,02 m/s² atau laju sampling berbeda lebih dari 10% terhadap salah satu rekaman referensi. Ambang dan batas minimum penyebut merupakan keputusan desain proyek, bukan batas kerusakan industri yang tervalidasi.

### Analisis tambahan (v1.1)

Kontribusi sumbu dihitung sebagai $100\,(RMS_j/RMS_{resultan})^2$. Ini merupakan proporsi kuadrat percepatan, bukan energi mekanik fisik atau identifikasi kerusakan. Daftar puncak menampilkan maksimum lokal pada bin FFT dalam rentang analisis, minimal 0,005 m/s² dan 5% dari puncak lokal terbesar, dengan jarak minimum dua resolusi nominal. Ambang ini hanya untuk tampilan; tidak mengubah algoritma frekuensi dominan maupun klasifikasi.

## Kompilasi dari Kode Sumber

### Prasyarat

| Perangkat lunak | Versi |
| :--- | :--- |
| JDK | 17 |
| Gradle | 8.9 |
| Android Gradle Plugin | 8.7.3 |
| Android SDK | 35 |
| Build Tools | 35.0.0 |

Kloning atau unduh repositori ini, kemudian jalankan perintah berikut dari direktori utama:

```bash
gradle :app:assembleDebug
```

Keluaran: `app/build/outputs/apk/debug/app-debug.apk`. Gradle Wrapper tidak disertakan; gunakan Gradle yang telah terinstal atau Android Studio.

### GitHub Actions

[Workflow kompilasi](.github/workflows/build.yml) mendukung push ke `main` atau `master`, eksekusi manual, dan tag versi (`v*`). Workflow menjalankan pengujian DSP, mengompilasi APK debug, memverifikasi tanda tangan, menghasilkan checksum SHA-256, dan mengunggah artifact. Tag versi juga memicu publikasi prarilis setelah kompilasi berhasil.

```mermaid
flowchart LR
    A[Push atau eksekusi manual] --> B[Pengujian DSP]
    B --> C[Kompilasi APK]
    C --> D[Verifikasi tanda tangan dan checksum]
    D --> E[Artifact]
    E -->|Tag versi| F[Prarilis]
```

Lihat [panduan deployment](docs/DEPLOYMENT.md) untuk konfigurasi dan pemecahan masalah.

## Pengujian

Jalankan pengujian DSP independen menggunakan JDK 17 dan Bash:

```bash
bash tests/run.sh
```

| Pengujian sintetis | Nilai teoritis | Hasil tercatat |
| :--- | ---: | ---: |
| Laju sampling | 200 Hz | 200 Hz |
| Frekuensi dominan | 25 Hz | 25 Hz |
| RMS resultan | 0.608276 m/s² | 0.608276 m/s² |
| RMS sumbu Z setelah penghilangan DC | 0.070711 m/s² | 0.070711 m/s² |

Lihat [laporan pengujian numerik](tests/results.txt) untuk seluruh 33 pemeriksaan. Pengujian ini memvalidasi komputasi, bukan akurasi sensor atau performa deteksi kerusakan.

## Struktur Repositori

```text
VibraCheck/
├── .github/workflows/   # CI dan distribusi APK
├── app/                 # Aplikasi Android
│   └── src/main/java/id/vibracheck/app/
│       ├── MainActivity.java
│       ├── Signal.java
│       └── Insights.java
├── docs/                # Dokumentasi algoritma dan deployment
├── tests/               # Pengujian DSP independen
├── build.gradle
├── settings.gradle
├── CHANGELOG.md
└── README.md
```

## Dokumentasi

| Dokumen | Isi |
| :--- | :--- |
| [Algoritma](docs/ALGORITHM.md) | Formulasi matematis, pengolahan sinyal, dan kendali kualitas |
| [Deployment](docs/DEPLOYMENT.md) | GitHub Actions, instalasi, dan pemecahan masalah |
| [Laporan pengujian](tests/results.txt) | Hasil verifikasi numerik |

## Keterbatasan dan Rencana Pengembangan

Akurasi bergantung pada bandwidth sensor, pemasangan, dan kualitas sampling. Pengurangan rata-rata mengasumsikan orientasi tetap; interpolasi tidak menghilangkan aliasing. Klasifikasi hanya mendeteksi peningkatan RMS, dan frekuensi dominan belum tentu merupakan frekuensi putaran. Aplikasi tidak menetapkan kepatuhan terhadap standar ISO maupun mengidentifikasi kerusakan spesifik.

Rencana validasi:

- [ ] Verifikasi kompilasi dan instalasi Android
- [ ] Perbandingan frekuensi dengan tachometer atau sumber getaran yang diketahui
- [ ] Perbandingan RMS dengan sensor referensi terkalibrasi
- [ ] Evaluasi keterulangan dan alarm palsu

## Referensi

1. Paramo-Balsa et al. (2022). *Measurement of the Speed of Induction Motors Based on Vibration with a Smartphone*. Applied Sciences, 12(7), 3371. [DOI](https://doi.org/10.3390/app12073371).
2. Ginart et al. (2011). *Smart Phone Machinery Vibration Measurement*. IEEE Aerospace Conference. [DOI](https://doi.org/10.1109/AERO.2011.5747577).
3. Harris, F. J. (1978). *On the Use of Windows for Harmonic Analysis with the Discrete Fourier Transform*. Proceedings of the IEEE, 66(1), 51–83. [DOI](https://doi.org/10.1109/PROC.1978.10837).
4. NIST/SEMATECH. [Detection of Outliers](https://itl.nist.gov/div898/handbook/eda/section3/eda35h.htm).
5. Android Developers. [Sensors overview](https://developer.android.com/develop/sensors-and-location/sensors/sensors_overview).

## Kontribusi

Untuk laporan bug yang dapat direproduksi, sertakan versi Android, model perangkat, langkah reproduksi, dan log terkait. Untuk perubahan algoritma, sertakan dasar perubahan dan pengujian numerik yang sesuai.

## Lisensi

Lisensi belum ditentukan pada proyek ini. Pemilik repositori perlu memilih lisensi sebelum mengizinkan distribusi ulang atau penggunaan kembali.

---

<div align="center">

**VibraCheck** · Teknik Elektro · Proyek Akademik

</div>
