# Dokumentasi teknis VibraCheck

## Penggunaan
- Masukkan nama objek yang unik untuk mesin dan kondisi operasi (mis. Kipas A - kecepatan 1). Setiap objek memiliki referensi dan riwayat sendiri.
- Pasang ponsel pada dudukan stabil di bagian tetap yang aman, dengan mesin mati saat memasang; gunakan pengawasan laboratorium. Jangan dekat bagian bergerak/panas/bertegangan. Jangan memegang ponsel saat merekam.
- Rekam referensi dari kondisi diketahui normal sedikitnya 5 kali; sebaiknya 15–30 kali untuk memperoleh estimasi variasi yang lebih baik. Posisi, orientasi, kecepatan, beban dan pemasangan harus konsisten. Aplikasi menyimpan maksimal 30 rekaman referensi per objek.
- Tekan Ukur getaran. Setelah stabilisasi 1 detik, aplikasi merekam sekitar 10 detik. Hasil ditampilkan bersama perbandingan referensi bila tersedia. Riwayat menyimpan 100 ringkasan per objek, menampilkan 10 terakhir.
- Mode simulasi menguji sinyal 25 Hz dan 50 Hz sintetis dan tidak mengubah referensi atau riwayat pengukuran. Ekspor CSV berisi metadata, data tiga sumbu setelah interpolasi dan pengurangan mean, dan spektrum; bukan data mentah asli. Hasil terakhir hanya tersedia selama Activity masih hidup; ekspor sebelum keluar.

## Algoritma & dasar penelitian
1. Sensor Android TYPE_ACCELEROMETER (m/s²), permintaan periode 5 ms, sampling aktual dihitung dari timestamp sensor: Fs=(M-1)/(t_last-t_first). Frekuensi aktual bergantung perangkat. Data yang memiliki Fs <25 Hz, durasi <8 s, jitter interval >35%, gap >4× median interval, atau |a| >=98% range sensor ditolak. Batas QC adalah pilihan desain, bukan angka dari penelitian. Interpolasi linear pada grid seragam; interpolasi tidak menghilangkan aliasing.
2. Mean setiap sumbu dikurangi (menghilangkan komponen DC/gravitasi bila orientasi tetap). Ini bukan kompensasi gravitasi untuk ponsel yang bergerak/berotasi.
3. RMS resultan = sqrt(mean(ax²+ay²+az²)); RMS tiap sumbu, peak resultan, crest factor = peak/RMS. RMS dihitung dari rekaman detrended penuh (tidak dibatasi band spektrum). Ginart dkk. (2011) menggunakan RMS getaran smartphone dan juga estimasi velocity; aplikasi ini hanya melaporkan acceleration, bukan mengklaim penilaian velocity ISO.
4. Hann window w[n]=0.5(1-cos(2πn/(N-1))); radix-2 FFT dengan zero padding ke pangkat dua berikutnya. Amplitudo satu sisi per sumbu A_j[k]=2|FFT(w·a_j)[k]|/sum(w) untuk k>0 dalam band yang digunakan. Resultan spektrum = sqrt(Ax²+Ay²+Az²), berbeda faktor sqrt(3) dari definisi RMS antar sumbu Paramo-Balsa dkk. (2022), sehingga lokasi puncak tetap sama. Pencarian puncak 2 Hz hingga 0.4 Fs; interpolasi parabola 3 bin untuk estimasi puncak. Amplitudo minimal 0.005 m/s² adalah parameter tampilan, bukan noise floor terkalibrasi. Resolusi nominal = Fs/N data (bukan grid zero padding); Hann memperlebar main lobe. Batas 0.4 Fs adalah margin konservatif, bukan bukti tidak ada aliasing.
5. Baseline per objek: median m, MAD=median(|RMS_i-m|), s=1.4826 MAD. Skor satu sisi Z=(RMS-m)/max(s,0.05m,0.01 m/s²). Z<3: dalam rentang referensi; 3<=Z<6: perubahan terdeteksi; Z>=6: perubahan besar. Untuk m<0.02 m/s², tidak mengklasifikasi. Sampling pengukuran harus dalam 10% dari masing-masing Fs referensi. Median/MAD terinspirasi statistik robust; ambang 3/6, floor, jumlah sampel dan arah satu sisi adalah pilihan proyek yang belum divalidasi. Tidak mendeteksi penurunan RMS, atau perubahan frekuensi saja. Tidak ada klaim probabilitas kerusakan atau diagnosis jenis fault.

## Rujukan
- Paramo-Balsa, P., Roldan-Fernandez, J. M., Gonzalez-Longatt, F., & Burgos-Payan, M. (2022). Measurement of the Speed of Induction Motors Based on Vibration with a Smartphone. Applied Sciences, 12(7), 3371. https://doi.org/10.3390/app12073371
- Ginart et al. (2011). Smart Phone Machinery Vibration Measurement. IEEE Aerospace Conference. https://doi.org/10.1109/AERO.2011.5747577
- Harris, F. J. (1978). On the Use of Windows for Harmonic Analysis with the Discrete Fourier Transform. Proceedings of the IEEE, 66(1), 51–83. https://doi.org/10.1109/PROC.1978.10837
- NIST/SEMATECH e-Handbook of Statistical Methods, Detection of Outliers. https://itl.nist.gov/div898/handbook/eda/section3/eda35h.htm
- Android Developers, Sensors Overview. https://developer.android.com/develop/sensors-and-location/sensors/sensors_overview

## Rencana validasi laboratorium
Bandingkan frekuensi dominan dengan sumber getaran/tachometer yang diketahui (bila puncak memang frekuensi rotasi). Bandingkan RMS dengan accelerometer referensi terkalibrasi pada titik dan band yang setara. Ulangi kondisi normal dan kondisi operasi berbeda yang aman, catat variasi, MAE/galat relatif dan false alarm. Jangan sengaja merusak mesin atau membuat kondisi berbahaya. Hasil uji sintetis hanya memverifikasi perhitungan, bukan akurasi sensor atau performa klasifikasi di lapangan. Aplikasi ini bukan pengganti alat ukur industri atau instrumen keselamatan.
