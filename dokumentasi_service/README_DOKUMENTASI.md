# Dokumentasi Screenshot Implementasi Service Layer (Pertemuan 9)

## 1. Identitas Project

| Keterangan | Nilai |
|---|---|
| Folder project | `C:\Local_Disk\my-projects\Homeschooling` |
| Nama project | Personal Homeschooling Learning System |
| `groupId` / `artifactId` | `id.edu.homeschool` / `personal-homeschooling-learning-system` |
| Bahasa dan runtime | Java 21 |
| Build tool | Apache Maven 3.9.16 (wrapper) |
| Antarmuka | Java Swing (`id.edu.homeschool.ui`) |
| Penyimpanan | SQLite (`homeschooling.db`) melalui `id.edu.homeschool.repository` |
| Entry point | `src/main/java/id/edu/homeschool/Main.java` |

Struktur utama di bawah `src/main/java/id/edu/homeschool/`:

- `model/` — objek data dan aturan validasi data, misalnya `UserAccount`, `LearningTask`, `Evaluation`.
- `repository/` — lapisan akses database / DAO, misalnya `Repository<T>`, `SqliteRepository`, `TaskDao`, `TaskProgressDao`, dan `ApplicationRepositories`.
- `service/` — logika bisnis dan orkestrasi, misalnya `AuthService`, `ConnectionService`, `LearningService`, `LearningWorkspaceService`.
- `ui/` — View/FORM berbasis Swing, misalnya `AuthScreen`, `DashboardPage`, `TaskPage`, `ProgressPage`.

> Catatan: project ini memakai nama paket `repository` untuk peran DAO dan `ui` untuk peran View. Tidak ada paket bernama `dao` atau `view`.

## 2. Pemeriksaan Git History dan Kondisi Before

Riwayat Git yang diperiksa:

```text
7872c2f Redesign UI with Apple Liquid Glass design system and refresh screenshots/README
ac22f83 Redesign README sebagai showcase GitHub premium
6e35dc8 Tambah live search
83cb5c1 Upgrade Diagram
fbc76c2 Migrasi JSON ke SQLlite
7e6e130 Initial commit - Homeschooling v1.0
```

Hasil pemeriksaan:

- Commit paling awal (`7e6e130`) sudah memiliki paket `service/` beserta `AuthService`, `ConnectionService`, `LearningService`, dan `LearningWorkspaceService`.
- Tidak ditemukan commit lama yang menunjukkan kondisi Fat GUI, yaitu kode ketika validasi, perhitungan, dan SQL menumpuk di dalam event listener Swing.
- Oleh karena itu, screenshot `01_before_service.png` **bukan bukti historis project**. Screenshot tersebut adalah **Ilustrasi Kondisi Before Service (Rekonstruksi Konseptual)** yang dibuat berdasarkan fitur dan aturan bisnis yang benar-benar ada di aplikasi ini: registrasi akun, email unik, kata sandi 12–128 karakter, huruf + angka, dan hash kata sandi.

File ilustrasi disimpan di:

```text
dokumentasi_service/ilustrasi/AuthScreenFatGui_Ilustrasi.java
```

File ini sengaja diletakkan di luar `src/main/java`, sehingga tidak dikompilasi dan tidak dijalankan oleh aplikasi.

## 3. Kondisi Before (Rekonstruksi Konseptual)

Ilustrasi Fat GUI menunjukkan satu `ActionListener` yang melakukan semua hal sekaligus:

1. Membaca teks dari komponen GUI.
2. Validasi dengan `if ... throw new Exception(...)`.
3. Query SQL langsung dengan `DriverManager`, `PreparedStatement`, dan `ResultSet`.
4. Perhitungan/konversi (hash kata sandi dan skor kualitas) di dalam listener.
5. `INSERT` langsung ke database.
6. Menampilkan pesan kesuksesan/error dengan `JOptionPane`.

Konsekuensinya: logika bisnis sulit diuji tanpa membuka GUI, aturan bisnis tersebar di banyak listener, dan perubahan media penyimpanan akan menyentuh kode tampilan.

## 4. Implementasi After

Kondisi terbaru project sudah memisahkan tanggung jawab:

### View (`id.edu.homeschool.ui`)

- Mengambil input dari komponen Swing.
- Memanggil metode Service, misalnya `auth.login(...)` pada `AuthScreen.java` baris 233 dan `auth.registerStudent(...)` / `auth.registerTeacher(...)` pada baris 344–346.
- Menampilkan hasil atau pesan error.
- Menangani `RuntimeException` dengan `try-catch`, lalu memanggil `showError(exception.getMessage())`. Contoh: `AuthScreen.java` baris 232–240 dan 338–360; `ProgressPage.java` baris 59–84.

### Service (`id.edu.homeschool.service`)

- Tidak mengimpor `javax.swing.*` atau `java.awt.*`.
- Tidak menjalankan query SQL secara langsung.
- Menerima parameter berupa `String` token sesi, ID, dan objek Model; mengembalikan Model atau record DTO seperti `UserSession`, `AccountSummary`, `ProgressReport`, dan `List<LearningTask>`.
- Menyimpan referensi DAO/repository sebagai field, misalnya:
  - `AuthService`: `private final Repository<UserAccount> accounts;` (`AuthService.java` baris 15).
  - `ConnectionService`: repository `accounts`, `invitations`, `requests`, `connections` (baris 28–31).
  - `LearningWorkspaceService`: `private final ApplicationRepositories repos;` (baris 35).
- Melakukan validasi bisnis dengan `if` dan melempar exception. Project memakai subclass exception yang lebih spesifik, yaitu `IllegalArgumentException`, `IllegalStateException`, dan `SecurityException`, bukan penulisan harfiah `throw new Exception`. Contoh:
  - `AuthService.java` baris 101–122: panjang kata sandi, huruf + angka, format email, field wajib.
  - `ConnectionService.java` baris 70–95: kode undangan wajib, format kode, duplikasi permintaan.
  - `LearningService.java` baris 84 dan 97–103: rentang tanggal dan keberadaan data referensi.
- Melakukan perhitungan bisnis di Service, misalnya `ProgressReport.taskCompletionPercent()`, `goalAchievementPercent()`, rata-rata persentase evaluasi di `LearningService.progress(...)`, dan `LearningWorkspaceService.progress(...)`.
- Menyimpan data melalui DAO, misalnya `accounts.save(account)` pada `AuthService.java` baris 43 dan `repos.tasks()::save` pada `LearningWorkspaceService.java` baris 111.

### DAO / Repository (`id.edu.homeschool.repository`)

- Satu-satunya lapisan yang berbicara dengan SQLite.
- Contoh query dan `PreparedStatement` berada di `TaskDao.java` baris 36–76, `TaskProgressDao.java`, dan `SqliteRepository.java`.
- Mengubah `SQLException` menjadi `RepositoryException` sehingga Service tidak perlu menangani detail JDBC.

## 5. Validasi dan Exception Handling

- Validasi bisnis berada di Service, bukan di event listener GUI.
- Service melempar exception ketika aturan dilanggar. GUI tidak mengubah exception menjadi komponen GUI; GUI hanya menerima pesan dan menampilkannya.
- View membungkus pemanggilan Service dengan `try-catch`. Pada registrasi, `finally` juga membersihkan array kata sandi dari memori.
- Contoh pesan yang ramah pengguna terlihat pada screenshot `06_validation_result.png`: ketika kata sandi demo salah, Service melempar `SecurityException("Email atau kata sandi tidak valid, atau akun tidak aktif.")` dan `AuthScreen` menampilkannya di `Notice` merah.

## 6. Hasil Pengujian yang Benar-benar Dilakukan

| Pemeriksaan | Hasil |
|---|---|
| Kompilasi segar seluruh source utama dengan `javac` Java 21 ke direktori sementara | Berhasil, `exit code 0`, 168 file `.class` dihasilkan. Hanya catatan deprecation dan unchecked yang sudah ada. |
| `mvnw.cmd -B compile` | `BUILD SUCCESS` |
| `mvnw.cmd -B test` | `BUILD SUCCESS`; **86 test, 0 failure, 0 error, 0 skipped**; durasi 4 menit 28 detik. |
| Service dapat dipanggil dari View | Ya. `AuthScreen`, `TaskPage`, `ProgressPage`, `DashboardPage`, dan halaman lain memanggil metode `AuthService` / `LearningWorkspaceService` / `ConnectionService`. |
| Service mengimpor `javax.swing.*` atau `java.awt.*` | Tidak ditemukan. |
| Service menjalankan SQL langsung | Tidak ditemukan (`SELECT`, `INSERT`, `UPDATE`, `DELETE`, `java.sql` tidak ada di paket `service`). |
| Akses database melalui DAO | Ya, melalui `Repository<T>` / `ApplicationRepositories` / `TaskDao` / `TaskProgressDao`. |
| Parameter dan nilai kembalian Service | Berupa data/Model/DTO, bukan `JButton`, `JPanel`, `JFrame`, atau komponen GUI lain. |
| Validasi dan exception handling | Ya. Diuji oleh test Service seperti `AuthServiceTest`, `ConnectionServiceTest`, `LearningWorkspaceServiceTest`, dan oleh percobaan login salah pada screenshot 06. |

JDK 21 diunduh ke folder sementara di luar project (`%LOCALAPPDATA%\Temp\opencode\jdk21`) hanya untuk menjalankan kompilasi, test, dan aplikasi. Dependency project tidak diubah.

## 7. Daftar Screenshot

| File | Keterangan |
|---|---|
| `01_before_service.png` | **Ilustrasi Kondisi Before Service (Rekonstruksi Konseptual)**. Editor Windows Notepad menampilkan file `AuthScreenFatGui_Ilustrasi.java`: validasi, query SQL, perhitungan/hash, dan `throw new Exception` berada di satu event listener. Bukan kode historis project. |
| `02_after_structure.png` | File Explorer menampilkan struktur paket asli: `model`, `repository` (DAO), `service`, `ui` (View), dan `Main.java`. |
| `03_after_service_class.png` | `AuthService.java` asli di Notepad: deklarasi `Repository<UserAccount>`, constructor, registrasi, validasi email duplikat, hash kata sandi, dan `accounts.save(...)`. |
| `04_after_view_integration.png` | `AuthScreen.java` asli di Notepad: event listener mengambil input, memanggil `auth.registerStudent(...)` / `auth.registerTeacher(...)`, dan menangani error dengan `catch (RuntimeException exception)`. |
| `05_application_running.png` | Jendela Swing aplikasi yang benar-benar berjalan, sudah login sebagai akun demo pengajar, menampilkan Dashboard dengan data dari SQLite demo bawaan aplikasi. |
| `06_validation_result.png` | Layar login asli setelah kata sandi salah sengaja dimasukkan. Muncul pesan error dari Service: “Email atau kata sandi tidak valid, atau akun tidak aktif.” Kata sandi salah tersebut adalah data dummy untuk pengujian. |

Semua gambar adalah tangkapan jendela nyata dari desktop Windows (Notepad, File Explorer, dan jendela Java Swing) menggunakan Windows API `PrintWindow`. Tidak ada screenshot yang dibuat dari HTML/mockup atau dengan menggambar tiruan IDE.

## 8. Catatan Data dan Keterbatasan

- Data pada `05_application_running.png` berasal dari `DemoDataService` bawaan project. Akun demo dan konten percontohan dibuat oleh aplikasi itu sendiri di direktori data sementara, bukan data palsu yang diklaim sebagai data asli pengguna.
- Pada `06_validation_result.png`, input kata sandi salah adalah nilai dummy yang memang sengaja dipakai untuk memicu validasi.
- Untuk menjaga database pengguna, aplikasi dijalankan dengan `user.home` yang diarahkan ke folder sementara. Pada percobaan awal, sebelum pengalihan tersebut berhasil, aplikasi sempat membuka database di lokasi default `~/.homeschooling-learning-system/data`; tidak ada penghapusan atau perubahan skema yang dilakukan, tetapi waktu modifikasi file database dapat berubah. Selanjutnya semua proses memakai folder data terpisah.
- Tidak tersedia IDE Java terpasang di mesin ini, sehingga editor yang dipakai untuk screenshot kode adalah Windows Notepad. Kode pada screenshot tidak diubah atau disunting.
- Tidak ada commit/push yang dilakukan. File project lama tidak dihapus atau ditimpa. Satu-satunya file baru di dalam project adalah folder dokumentasi ini beserta file ilustrasi Before.
