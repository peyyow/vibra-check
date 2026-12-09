# Catatan perubahan

## 1.1.0 — Pembaruan antarmuka dan analisis

- Navigasi bawah empat halaman dengan kartu, ikon vektor, dan identitas visual baru.
- Pemilihan objek berdasarkan nama, kesiapan referensi dan ringkasan terakhir.
- Timer pengukuran, jumlah sampel, pembatalan, dan empat skenario simulasi terisolasi dari data mesin.
- Metrik perbandingan referensi, kontribusi kuadrat RMS tiap sumbu, pemilihan sumbu dan zoom 0,5 detik pertama.
- Daftar maksimum lima puncak spektrum dan indikator frekuensi dominan.
- Kualitas data, tren RMS dari 20 pengukuran terakhir dan ekspor ringkasan CSV.
- Riwayat baru terstruktur (100 per objek) dengan pembacaan riwayat teks lama; tidak ada migrasi destruktif.
- Algoritma `Signal.java` tetap identik. `Insights.java` berisi turunan hasil analisis untuk tampilan.
- 19 pengujian inti dan 14 pengujian analisis tambahan lulus pada JVM. Build Android dan pengujian fisik belum dijalankan.
- Workflow menyertakan perbaikan paket SDK `platform-tools`.

## 1.0.0 — Prototipe awal

Akuisisi akselerometer, resampling, RMS, FFT, referensi Median/MAD, riwayat, dan ekspor CSV.
