# Laporan Pengecekan dan Perbaikan Proyek Homeschooling_Project

Tanggal pengecekan: 21 Desember 2026
Proyek: Homeschooling_Project (aplikasi desktop Java Swing + SQLite untuk manajemen homeschooling)
Sumber file: Homeschooling_Project-main.zip (unduhan branch main dari GitHub)

## 1. Metode Pengecekan

Pengecekan dilakukan dengan cara berikut:

1. File ZIP diekstrak dan struktur proyek diperiksa. Proyek berisi 115 file Java utama dan 23 file tes, dibangun dengan Maven dan Java 21 (sesuai pom.xml).
2. Seluruh file Java di-compile menggunakan Java 21.
3. Seluruh tes otomatis (JUnit) dijalankan, total 86 tes.

## 2. Hasil Pengecekan Awal

- Compile: berhasil untuk semua file, tidak ada error sintaks atau tipe data.
- Tes otomatis: 85 dari 86 tes lulus, 1 tes gagal.

Tes yang gagal adalah `seedingCreatesAccountsConnectionsAndLearningRecords` pada file `src/test/java/id/edu/homeschool/service/DemoDataServiceTest.java`. Tes ini memeriksa kelengkapan data demo siswa bernama Dimas dan berhenti pada baris 60, yaitu pemeriksaan jumlah sesi belajar.

Setelah ditelusuri, data demo Dimas yang dibuat oleh `DemoDataService.java` ternyata kurang lengkap dibanding yang dituntut tes:

| Data demo Dimas | Sebelum perbaikan | Minimal menurut tes |
|---|---|---|
| Sesi belajar | 4 | 6 |
| Evaluasi | 5 | 6 |
| Target belajar (goals) | 3 | 4 |

Error ini tidak membuat aplikasi crash. Penyebabnya adalah ketidakcocokan antara data demo dan tesnya: data demo belum dilengkapi, sedangkan tes dirancang untuk memastikan data demo lengkap.

## 3. Perbaikan yang Dilakukan

Perbaikan hanya dilakukan pada satu file, yaitu `src/main/java/id/edu/homeschool/service/DemoDataService.java`, pada bagian rencana data demo siswa Dimas:

1. Sesi belajar ditambah 2, yaitu sesi Bahasa Indonesia dan Bahasa Inggris, sehingga total menjadi 6 sesi.
2. Evaluasi ditambah 1, yaitu evaluasi Bahasa Indonesia dengan nilai 90, sehingga total menjadi 6 evaluasi.
3. Target belajar ditambah 1, yaitu target menghafal lima puluh kosakata bahasa Inggris bertema rumah, sehingga total menjadi 4 target.

Logika aplikasi tidak diubah. File lain tidak disentuh.

## 4. Hasil Setelah Perbaikan

- Compile ulang: berhasil.
- Tes otomatis: 86 dari 86 tes lulus, tidak ada yang gagal.

## 5. Catatan Lain

Ditemukan beberapa peringatan (warning) yang tidak menghalangi aplikasi berjalan:

- Class `StudentProfile` sudah ditandai deprecated (usang) tetapi masih dipakai di `ApplicationRepositories.java`, `JsonToSqliteMigrator.java`, dan `LearningService.java`. Ini sisa desain lama dan sebaiknya dibersihkan pada pengembangan berikutnya.
- Ada satu unchecked cast di `src/main/java/id/edu/homeschool/ui/design/DataTable.java` baris 164.
- Tampilan GUI Swing belum diuji secara visual; yang teruji adalah logika program, database SQLite, dan service melalui tes otomatis.
- Perbaikan data demo berlaku untuk database baru. Database yang sudah pernah dibuat tidak otomatis bertambah datanya, karena proses seeding data demo hanya berjalan satu kali.

## 6. Kesimpulan

Proyek Homeschooling_Project secara umum sehat: seluruh kode berhasil di-compile dan setelah perbaikan kecil pada data demo, seluruh 86 tes otomatis lulus. Satu-satunya error yang ditemukan adalah ketidaklengkapan data demo siswa Dimas, dan error tersebut sudah diperbaiki pada file `DemoDataService.java` yang dilampirkan bersama laporan ini.
