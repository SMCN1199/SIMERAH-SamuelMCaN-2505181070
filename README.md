# SIMERAH — Sistem Informasi Koperasi Desa Merah Putih

Aplikasi desktop berbasis Java Swing dan MySQL untuk layanan mandiri (self-service) pangan pada Koperasi Desa Merah Putih, dilengkapi pencarian unit Kopdes terdekat menggunakan formula Haversine, visualisasi peta koordinat 2D, serta perhitungan harga subsidi berbasis kelompok kesejahteraan Desil (DTKS/P3KE).

## Fitur Utama
1. Kios Self-Service Warga: Pengurutan unit Kopdes terdekat dari titik lokasi warga, visualisasi peta koordinat 2D & tautan OpenStreetMap, perhitungan tarif otomatis berbasis Desil (Desil 1-2 Prioritas, Desil 3-4 Rentan, Desil 5+/Umum), serta pencetakan struk digital berkode KMP-XXXX.
2. Manajemen Unit Kopdes & Stok (CRUD): Penambahan, pembaruan, dan penghapusan unit Kopdes beserta koordinat GPS serta pembaruan stok inventaris secara langsung ke database MySQL.
3. Riwayat Transaksi & Ekspor Laporan: Pemantauan riwayat transaksi dari MySQL dan ekspor laporan inventaris stok ke format .CSV maupun .TXT.

## Cara Menjalankan
1. Impor berkas skema_simerah.sql ke MySQL Server.
2. Pastikan kredensial pada basisdata/KoneksiDB.java sesuai dengan akun MySQL lokal (simerah_user / simerah123).
3. Jalankan gui.JendelaUtama melalui NetBeans (Shift + F6).
4. Jalankan pengujian unit JUnit 5 pada pengujian.SimerahTest (Ctrl + F6).
