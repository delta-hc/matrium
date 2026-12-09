# Matrium

Aplikasi Android sederhana untuk mengisi matriks dan menyelesaikan soal matriks
langkah demi langkah. Setiap operasi mencetak rumus, substitusi angka, langkah
antara, dan hasil akhir di panel **terminal**.

![Ikon Matrium](icon-preview.png)

## Fitur

- Matriks kosong A dan B yang bisa diisi langsung (1×1 sampai 6×6).
- Sel kosong otomatis dianggap `0`; angka desimal memakai titik (contoh `2.5`).
- Operasi:
  - determinan `det(A)`
  - invers `A^-1`
  - transpose `A^T`
  - rank `rank(A)` dengan eliminasi Gauss
  - penjumlahan `A + B`
  - pengurangan `A − B`
  - perkalian `A × B`
  - trace `tr(A)`
- Terminal menampilkan:
  - rumus umum,
  - matriks/minor/kofaktor,
  - perhitungan per elemen atau per baris,
  - hasil akhir dan pengecekan `A · A^-1 = I` untuk invers.
- Terminal punya gulir sendiri (tidak direbut scroll halaman), plus tombol
  **SALIN** dan **HAPUS** di header terminal.
- Tombol **isi contoh** memuat matriks 3×3 siap hitung.
- Tampilan flat: tanpa gradasi, palet warna hangat (coral, mustard, teal, biru,
  plum, olive), bukan neon.
- Logo pixel-M dari susunan baris–kolom, tersedia sebagai ikon aplikasi adaptif
  dan ikon legacy.

## APK

APK hasil build:

```
dist/Matrium.apk
```

Spesifikasi: `minSdk 24`, `targetSdk 34`, ditandatangani dengan debug keystore.
Pasang lewat ADB:

```bash
adb install -r dist/Matrium.apk
```

## Cara pakai

1. Pilih tab **A** atau **B**.
2. Atur jumlah **baris** dan **kolom** dengan tombol `−` / `+`.
3. Isi sel matriks.
4. Tekan salah satu tombol operasi. Terminal otomatis digulir ke hasil dan
   menampilkan seluruh langkah.

Untuk operasi biner (`A+B`, `A−B`, `A×B`), isi kedua matriks. Ukuran harus cocok
(penjumlahan/pengurangan) atau kolom A = baris B (perkalian); jika tidak, terminal
menjelaskan penyebabnya.

## Struktur sumber

```
app/src/main/AndroidManifest.xml
app/src/main/java/com/matrium/app/
  MainActivity.java      UI, input matriks, terminal
  MatrixEngine.java      solver murni Java + langkah perhitungan
  Report.java            transkrip hasil dengan style baris
  LogoMView.java         logo pixel-M untuk header
app/src/main/res/        warna, tema, ikon adaptif + PNG legacy
tools/EngineSmokeTest.java
tools/test-engine.sh
build.sh
```

## Build

Prasyarat: JDK 17+, Android SDK platform 34, Android build-tools 34, dan
`aapt2`, `zipalign`, `apksigner` (script memakai tool Debian native pada host
arm64 bila tool SDK tidak bisa dieksekusi).

```bash
./build.sh
```

Output: `dist/Matrium.apk`.

Uji mesin matematika tanpa perangkat:

```bash
tools/test-engine.sh
```

Uji ini membandingkan determinan dengan ekspansi permutasi independen untuk
matriks acak 1×1 sampai 6×6, mengecek invers lewat `A · A^-1 = I`, rank, trace,
operasi biner, dan pesan kesalahan (matriks singular/tidak persegi/ukuran beda).

Catatan: APK belum diuji pada emulator/perangkat fisik di lingkungan build ini.
Validasi yang sudah dilakukan: build resource/manifest, dex, signature v2/v3,
zipalign, dan pengujian numerik solver di JVM.
# matrium
