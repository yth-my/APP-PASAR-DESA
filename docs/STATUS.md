# Status Pasar Lembur

- Nama final: **Pasar Lembur** (dipilih Kang, 25 Desember 2026).
- Subjudul Play Store: Pasar Lembur — Pasar Online Desa Tanjungsari Timur.
- Package: `id.edunusa.pasarlembur`, versi 1.1 (versionCode 2), minSdk 24,
  targetSdk/compileSdk 36.
- Tahap ini: fondasi Android offline v1.1 (katalog contoh 12 produk, 5 dusun,
  header hijau + pita info desa, pencarian, chip kategori terpilih jelas,
  kartu 2 kolom dengan ilustrasi produk programatis + badge diskon/harga
  coret contoh, halaman keranjang + checkout COD simulasi, navigasi bawah
  Beranda/Keranjang/Akun contoh). v1.0 sudah dites Kang di HP dan berfungsi;
  v1.1 menunggu tes Kang dari artifact GitHub Actions.
- Belum ada: server produksi, akun per pengguna, Midtrans/QRIS, chat, push.
  Pembayaran sementara COD/simulasi. Komisi pengelola yang direncanakan 3%
  sejak uji coba, dipotong dari aliran uang (keputusan Kang 24 Desember 2026).
- Sumber kebenaran proyek: repo private `yth-my/APP-PASAR-DESA` untuk file
  teks; ZIP `pasar-lembur-android.zip` untuk salinan lengkap termasuk ikon
  PNG dan gradle-wrapper.jar. Keduanya tidak sinkron otomatis.
- Build di GitHub: workflow `.github/workflows/build.yml` (push ke `main`
  + manual) membangun APK debug + AAB rilis sebagai artifact 30 hari,
  tanpa Android Studio. Workflow mengunduh gradle-wrapper.jar resmi
  9.9.4 (checksum diverifikasi); ikon memakai adaptif vektor agar build
  repo-only jalan. AAB ditandatangani hanya bila secret
  `PASAR_LEMBUR_*` ditambahkan Kang di GitHub Settings > Secrets;
  tanpa secret AAB tidak ditandatangani dan belum bisa ke Play Store.
