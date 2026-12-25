# Pasar Lembur

**Pasar Lembur — Pasar Online Desa Tanjungsari Timur** (Kecamatan Cikaum,
Kabupaten Subang). Nama final dipilih Kang pada 25 Desember 2026.

Proyek Android asli: beranda katalog contoh yang berjalan offline dengan
header hijau, pita info desa, pencarian, chip kategori, kartu produk
2 kolom berilustrasi, halaman keranjang, dan navigasi bawah
(Beranda/Keranjang/Akun). Produk contoh dari lima dusun
(Krajan 1, Krajan 2, Lampeni, Turi, Kurutug). Ilustrasi produk digambar
programatis di kode (bukan foto asli, tanpa file gambar biner) agar repo
tetap berisi file teks dan aplikasi ringan/offline.

> **Status jujur tahap ini:** backend produksi **belum ada**. Belum ada server,
> akun per pengguna, pembayaran Midtrans/QRIS, chat, maupun push notification.
> Semua produk adalah data contoh berlabel DEMO dan pembayaran yang direncanakan
> sementara adalah COD/simulasi. Demo fitur lengkapnya ada di ruang
> "Pasar Online Desa"; aplikasi ini fondasi Android-nya.

## Identitas aplikasi

| Hal | Nilai |
|---|---|
| Nama aplikasi | Pasar Lembur |
| Subjudul Play Store | Pasar Lembur — Pasar Online Desa Tanjungsari Timur |
| Package / applicationId | `id.edunusa.pasarlembur` |
| versionName / versionCode | 1.1 / 2 |
| minSdk | 24 (Android 7.0) |
| targetSdk / compileSdk | 36 |
| Bahasa | Java (tanpa dependensi eksternal) |

## Versi toolchain (dipin di proyek)

| Komponen | Versi | Catatan |
|---|---|---|
| Gradle (wrapper) | 9.9.4 | `gradle/wrapper/gradle-wrapper.properties` |
| Android Gradle Plugin | 9.5.3 | di `build.gradle.kts` |
| JDK untuk menjalankan Gradle | 21 disarankan, minimal 17 | AGP 9.5.3 mensyaratkan Gradle ≥ 9.6.0 dan JDK ≥ 17; kombinasi di atas memenuhi syarat itu. Android Studio terbaru sudah membawa JDK yang cocok. |
| Java source/target | 17 | di `app/build.gradle.kts` |

## Build langsung di GitHub (tanpa Android Studio)

Repo ini punya workflow GitHub Actions di `.github/workflows/build.yml`
yang membangun **APK debug** dan **AAB rilis** di server GitHub:

- Otomatis jalan setiap ada push ke branch `main`.
- Bisa dijalankan manual: buka repo di GitHub → tab **Actions** →
  **Build Pasar Lembur** → **Run workflow**.
- Hasilnya diunduh dari halaman run yang selesai, bagian **Artifacts**:
  `pasar-lembur-apk-debug` (APK untuk tes di HP) dan
  `pasar-lembur-aab-release` (AAB rilis). Artifact disimpan **30 hari**,
  setelah itu terhapus otomatis — jalankan workflow lagi bila perlu.
- APK debug hasil GitHub bisa langsung dipasang di HP untuk pengujian.

Catatan isi repo: repo GitHub hanya berisi file teks proyek, jadi
`gradle-wrapper.jar` dan ikon PNG tidak tersimpan di repo. Workflow
mengunduh `gradle-wrapper.jar` resmi Gradle 9.9.4 dari repo Gradle dan
memverifikasi checksum SHA-256 resminya sebelum build. Ikon aplikasi
memakai ikon adaptif vektor (`res/mipmap-anydpi-v26` + `res/drawable`),
jadi build dari repo tetap jalan dan ikonnya tampil di Android 8.0 ke
atas; ikon PNG asli semua ukuran ada di ZIP proyek (dipakai perangkat
Android di bawah 8.0 bila build dari ZIP/Android Studio).

### Signing AAB dari GitHub (opsional, untuk Play Store)

Tanpa pengaturan tambahan, AAB hasil workflow **tidak ditandatangani**
dan belum bisa diunggah ke Play Store. Agar AAB ditandatangani keystore
Kang, tambahkan secret berikut di repo GitHub → **Settings → Secrets and
variables → Actions → New repository secret**:

| Secret | Isi |
|---|---|
| `PASAR_LEMBUR_KEYSTORE_BASE64` | File keystore `.jks` yang diubah ke teks base64 (mis. `base64 -w0 pasar-lembur-upload.jks`) |
| `PASAR_LEMBUR_KEY_ALIAS` | Alias key, misalnya `upload` |
| `PASAR_LEMBUR_KEYSTORE_PASSWORD` | Kata sandi keystore |
| `PASAR_LEMBUR_KEY_PASSWORD` | Kata sandi key |

Secret hanya dimasukkan Kang sendiri lewat halaman GitHub itu — **jangan
mengirim keystore atau kata sandinya lewat chat**, dan jangan menaruhnya
di file repo. Bila keempat secret ada, workflow otomatis menandatangani
AAB rilis; bila tidak ada, build tetap berhasil tanpa signing.

## Membuka di Android Studio

1. Ekstrak ZIP proyek ini ke folder pilihan.
2. Buka Android Studio → **Open** → pilih folder proyek (yang berisi
   `settings.gradle.kts`).
3. Tunggu Gradle sync selesai. Android Studio akan mengunduh Gradle 9.9.4 dan
   SDK platform 36 bila belum ada (butuh internet pada sync pertama).
4. Jalankan ke HP/emulator dengan tombol **Run ▶**.

## Build APK debug (untuk tes di HP)

Di Android Studio: **Build → Build App Bundle(s) / APK(s) → Build APK(s)**,
atau dari terminal di folder proyek:

```bash
./gradlew assembleDebug
```

Hasilnya di `app/build/outputs/apk/debug/app-debug.apk`. APK debug bisa
langsung dipasang di HP untuk pengujian, tetapi **tidak** untuk Play Store.

## Keystore dan build AAB rilis (Play Store)

Play Store menerima **AAB** (Android App Bundle) yang ditandatangani keystore
milik sendiri. Keystore ini ibarat kunci rumah aplikasi: **siapa pun yang
memegangnya bisa menandatangani aplikasi atas nama Kang**, jadi perlakukan
seperti kata sandi utama.

### 1. Buat keystore (sekali saja, simpan selamanya)

Di Android Studio: **Build → Generate Signed App Bundle / APK → Android App
Bundle → Create new…**, lalu isi lokasi file (misalnya di luar folder proyek,
`~/keystore/pasar-lembur-upload.jks`), kata sandi, dan alias (misalnya
`upload`). Atau lewat terminal:

```bash
keytool -genkeypair -v -keystore ~/keystore/pasar-lembur-upload.jks \
  -alias upload -keyalg RSA -keysize 2048 -validity 10000
```

Aturan mainnya:

- **Jangan pernah** memasukkan file keystore (`.jks`/`.keystore`) ke GitHub,
  ZIP proyek, atau chat. `.gitignore` proyek ini sudah memblokirnya.
- **Jangan menulis kata sandi keystore** di README, skrip, atau repo mana pun,
  termasuk repo private.
- Cadangkan keystore **hanya dalam bentuk terenkripsi** (misalnya arsip
  terenkripsi kata sandi kuat), dan simpan kata sandinya terpisah dari
  cadangannya. Simpan juga satu salinan fisik (flashdisk) di tempat aman.
- Keystore yang sama wajib dipakai untuk semua update berikutnya.

### 2. Build AAB rilis

Cara termudah: Android Studio → **Build → Generate Signed App Bundle / APK**,
pilih keystore di atas, varian **release**.

Cara terminal (kata sandi dibaca dari environment variable, tidak ditulis di
file proyek):

```bash
export PASAR_LEMBUR_KEYSTORE="$HOME/keystore/pasar-lembur-upload.jks"
export PASAR_LEMBUR_KEY_ALIAS="upload"
read -s PASAR_LEMBUR_KEYSTORE_PASSWORD; export PASAR_LEMBUR_KEYSTORE_PASSWORD
read -s PASAR_LEMBUR_KEY_PASSWORD; export PASAR_LEMBUR_KEY_PASSWORD
./gradlew bundleRelease
```

Hasilnya di `app/build/outputs/bundle/release/app-release.aab`.

### 3. Play App Signing

Saat pertama kali mengunggah AAB, aktifkan **Play App Signing** di Play
Console. Dengan itu Google memegang kunci penandatanganan akhir, dan file
keystore di atas berperan sebagai **upload key**. Bila upload key hilang,
Kang bisa meminta reset lewat Play Console (biasanya 1–2 hari kerja) — jauh
lebih aman daripada aplikasi sideload yang kuncinya hilang berarti tidak bisa
update lagi. Ikon 512×512 untuk halaman Play Store ada di
`docs/icon-play-store-512.png`.

## Struktur proyek

```text
PasarLembur/
├── .github/workflows/build.yml (build APK/AAB di GitHub Actions)
├── settings.gradle.kts
├── build.gradle.kts            (versi AGP dipin di sini)
├── gradle.properties
├── gradlew / gradlew.bat
├── gradle/wrapper/             (gradle-wrapper.properties + .jar)
├── docs/icon-play-store-512.png
└── app/
    ├── build.gradle.kts        (package, SDK, versi, signing dari env)
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/id/edunusa/pasarlembur/MainActivity.java
        └── res/                (strings, themes, mipmap ikon semua ukuran)
```

## Langkah berikutnya (belum dikerjakan)

1. Server produksi (VPS + domain) dan API katalog/pesanan/akun.
2. Pendaftaran payment gateway (rekomendasi riset: Midtrans) untuk QRIS/VA.
3. Akun per pengguna, mode penjual/kurir/pengelola, chat, push notification.
4. Penjual asli pertama (target 5, satu per dusun) menggantikan data contoh.
