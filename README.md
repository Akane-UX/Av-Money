# Av-Money

Aplikasi pencatat keuangan pribadi **Android Native (APK)** yang membawa desain Bento Grid monokrom ala **E-Management** (Dark/Light mode, solid black `#000000`, border tipis, slider alokasi pintar) dan memadukannya dengan pelacakan transaksi otomatis melalui **`NotificationListenerService`** Android.

## Fitur Utama

- **100% Lokal & Tanpa Login Bank**: Tidak meminta kredensial atau akses langsung ke akun m-banking. Semua pemrosesan dilakukan lokal di perangkat (SQLite) dan dilengkapi **filter anti-OTP** untuk mengabaikan kode verifikasi/keamanan.
- **Auto-Capture Notifikasi Transaksi**: Membaca notifikasi masuk dari aplikasi bank & e-wallet Indonesia (BCA mobile, myBCA, blu, Livin' by Mandiri, BRImo, BNI Mobile, wondr, SeaBank, Bank Jago, GoPay, OVO, DANA, ShopeePay, LinkAja, Flip, BSI, OCTO, Jenius, Allo Bank, serta aplikasi custom).
- **Klasifikasi Otomatis + Ruang Tunggu (Waiting Room)**:
  - Transaksi yang jelas (mis. makanan, kopi, jajan, bensin, kuota, listrik) otomatis diberi saran kategori dan masuk ke **Ruang Tunggu**.
  - Transaksi tidak menentu/ambigu (mis. **Top Up**, **Transfer**, QRIS tak dikenal) masuk ke **Ruang Tunggu** dengan status *Perlu Dipilih*.
- **Notifikasi Balik Interaktif**: Saat transaksi tertangkap, `Av-Money` mengirim notifikasi balik dengan tombol cepat 1-tap (`✓ <Saran Kategori>`, `Pilih Kategori`, `Abaikan`).
- **Auto-Learn Merchant**: Mengingat kategori pilihan pengguna untuk merchant tertentu pada transaksi berikutnya.
- **E-Management Budget Flow**: Setup Periode (Harian/Mingguan/Bulanan/Kustom) & Saldo Awal → Pilih/Tambah Kategori → Slider Alokasi Cerdas (auto-cap sisa saldo) → Dashboard Bento Grid + peringatan sisa budget (`<=40%` kuning, `<=15%` merah) + Simulator Uji Notifikasi.

## Build & Install

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
./gradlew testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
