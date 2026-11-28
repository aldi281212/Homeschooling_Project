# Laporan Implementasi Live Search dan Riwayat Tugas

**Project:** Personal Homeschooling Learning System  
**Lokasi:** `Homeschooling_Project-main`  
**Tanggal:** 27 November 2026  
**Bahasa/Framework:** Java 21, Java Swing, Maven, SQLite JDBC

---

## 1. Ringkasan

Fitur yang ditambahkan:

1. Tabel transaksi/riwayat `task_progress_history` yang berelasi dengan tabel master `tasks`.
2. Model dan DAO baru untuk tabel transaksi tersebut.
3. Penyimpanan riwayat dan pembaruan status tugas secara atomik dengan `commit()` dan `rollback()`.
4. Live Search pada halaman **Tugas** dan halaman baru **Riwayat tugas**.
5. Pencarian memakai query SQL `LIKE` dengan `PreparedStatement` melalui alur GUI -> Service -> DAO -> SQLite.
6. Hasil pencarian langsung tampil saat pengguna mengetik tanpa menekan tombol cari.
7. Jika kolom pencarian dikosongkan, seluruh data ditampilkan kembali.

Tidak ada fitur lama yang dihapus dan tidak ada project baru yang dibuat.

---

## 2. Arsitektur Live Search

```text
GUI (kolom Cari / DataTable)
        |
        v
LearningWorkspaceService.searchTasks / searchTaskHistory
        |
        v
TaskDao.searchForStudent / TaskProgressDao.searchByStudent
        |
        v
SQLite: SELECT ... WHERE ... LIKE ? ESCAPE '\'
```

- GUI tidak mengakses database secara langsung.
- Service melakukan pemeriksaan sesi, peran, relasi guru-siswa, dan kepemilikan data.
- DAO menjalankan query dengan `PreparedStatement`.
- SQLite mengeksekusi `LIKE`, bukan filter di memori Java.

---

## 3. File Baru

### 3.1 `src/main/java/id/edu/homeschool/model/TaskProgressAction.java`

Isi: enum aksi transaksi `COMPLETED` dan `REOPENED`, label tampilan, dan pembacaan nilai dari database.

Lokasi kode penting:
- Baris 5-6: `COMPLETED("Selesai")`, `REOPENED("Dibuka kembali")`
- Baris 15: `label()`
- Baris 20: `fromDatabase(String value)`

### 3.2 `src/main/java/id/edu/homeschool/model/TaskProgressEntry.java`

Isi: model untuk satu baris riwayat tugas.

Field utama:
- `id`
- `taskId`
- `studentAccountId`
- `action`
- `note`
- `recordedAt`
- `taskTitle` dan `subjectName` sebagai nilai tampilan hasil join.

Lokasi kode penting:
- Baris 11: deklarasi `public final class TaskProgressEntry`
- Baris 48: `getActionLabel()`
- Baris 60 dan 64: `getTaskTitle()` dan `getSubjectName()`

### 3.3 `src/main/java/id/edu/homeschool/repository/TaskProgressDao.java`

Isi: DAO untuk membaca, mencari, dan menulis riwayat tugas.

Lokasi kode penting:
- Baris 28 dan 33: `findByStudent(...)`
- Baris 41 dan 46: `searchByStudent(...)`
- Baris 63-98: query `SELECT` dengan join ke `tasks`, `learning_access_grants`, dan `subjects`
- Baris 73-76: query `LIKE` untuk judul tugas, mata pelajaran, catatan, dan aksi
- Baris 104-156: method `recordCompletion(...)` yang menjalankan transaksi
- Baris 135: `connection.commit()`
- Baris 149: `connection.rollback()`
- Baris 182: `escapeLike(...)` agar karakter `%` dan `_` dicari secara literal

Potongan inti transaksi:

```java
connection.setAutoCommit(false);

// 1. INSERT INTO task_progress_history ...
// 2. UPDATE tasks SET completed = ? WHERE id = ?

connection.commit();
```

Jika langkah kedua gagal:

```java
connection.rollback();
throw new RepositoryException(
        "Riwayat tugas tidak dapat disimpan; perubahan dibatalkan.", exception);
```

### 3.4 `src/main/java/id/edu/homeschool/repository/TaskDao.java`

Isi: DAO pencarian tabel master `tasks` menggunakan `LIKE`.

Lokasi kode penting:
- Baris 30: `searchForStudent(String studentAccountId, String teacherAccountId, String keyword)`
- Baris 49-51: pencarian pada `t.title`, `t.instructions`, dan `s.name`
- Baris 57: `connection.prepareStatement(sql.toString())`
- Baris 90: `escapeLike(...)`

Query utama:

```sql
SELECT t.id, t.subject_id, t.title, t.due_date, t.completed, t.instructions
FROM tasks t
JOIN learning_access_grants g
  ON g.resource_type = 'task' AND g.resource_id = t.id
LEFT JOIN subjects s ON s.id = t.subject_id
WHERE g.student_account_id = ?
  AND (t.title LIKE ? ESCAPE '\'
       OR t.instructions LIKE ? ESCAPE '\'
       OR s.name LIKE ? ESCAPE '\')
ORDER BY t.due_date ASC, t.title ASC
```

### 3.5 `src/main/java/id/edu/homeschool/ui/TaskHistoryPage.java`

Isi: halaman GUI **Riwayat tugas** dengan tabel dan Live Search.

Lokasi kode penting:
- Baris 18: deklarasi `TaskHistoryPage`
- Baris 35-40: pembuatan tabel dengan kolom Waktu, Tugas, Mata pelajaran, Aksi, Catatan
- Baris 43: `table.enableServerSearch(this::load)`
- Baris 53-59: method `load(String keyword)` yang memanggil Service
- Baris 62-72: `refresh()` untuk menangani pergantian siswa

Alur pemanggilan:

```text
TaskHistoryPage.load(keyword)
  -> LearningWorkspaceService.taskHistory / searchTaskHistory
  -> TaskProgressDao.findByStudent / searchByStudent
  -> SQLite LIKE
```

### 3.6 `src/test/java/id/edu/homeschool/service/LiveSearchServiceTest.java`

Test layanan dan transaksi:
- Baris 53: pencarian berdasarkan judul, mata pelajaran, dan instruksi
- Baris 60: kata kunci kosong mengembalikan semua data dan data siswa lain tetap privat
- Baris 70: perubahan status tugas membentuk riwayat yang dapat dicari
- Baris 86: kegagalan update master membatalkan riwayat melalui rollback

### 3.7 `src/test/java/id/edu/homeschool/ui/LiveSearchPageTest.java`

Test GUI:
- Baris 35: mengetik di kolom pencarian halaman Tugas langsung menyaring tabel
- Baris 53: mengosongkan kolom pencarian Riwayat tugas mengembalikan semua baris

---

## 4. File yang Diubah

### 4.1 `src/main/java/id/edu/homeschool/repository/DatabaseManager.java`

Perubahan: menambah tabel transaksi dan index.

Lokasi kode:
- Baris 150-159: `CREATE TABLE IF NOT EXISTS task_progress_history`
- Baris 238: index `idx_task_history_task`
- Baris 239: index `idx_task_history_student`

Skema:

```sql
CREATE TABLE IF NOT EXISTS task_progress_history (
  id TEXT PRIMARY KEY,
  task_id TEXT NOT NULL,
  student_account_id TEXT NOT NULL,
  action TEXT NOT NULL CHECK(action IN ('COMPLETED','REOPENED')),
  note TEXT NOT NULL DEFAULT '',
  recorded_at TEXT NOT NULL,
  FOREIGN KEY(task_id) REFERENCES tasks(id) ON DELETE CASCADE,
  FOREIGN KEY(student_account_id) REFERENCES accounts(id) ON DELETE CASCADE
);
```

### 4.2 `src/main/java/id/edu/homeschool/repository/ApplicationRepositories.java`

Perubahan: mendaftarkan DAO baru.

Lokasi kode:
- Baris 44-45: field `taskProgress` dan `taskSearch`
- Baris 51-52: pembuatan `TaskProgressDao` dan `TaskDao`
- Baris 90-91: getter `taskProgress()` dan `taskSearch()`

### 4.3 `src/main/java/id/edu/homeschool/service/LearningWorkspaceService.java`

Perubahan: method pencarian dan transaksi.

Lokasi kode:
- Baris 78-83: `searchTasks(...)`
- Baris 86-89: `taskHistory(...)`
- Baris 96-100: `searchTaskHistory(...)`
- Baris 128-138: `setTaskCompleted(...)` sekarang memanggil `TaskProgressDao.recordCompletion(...)`
- Baris 319-330: `requireStudentScope(...)` sebagai pemeriksaan akses bersama

Alur:

```text
TaskPage -> searchTasks -> TaskDao.searchForStudent -> SQLite
TaskHistoryPage -> taskHistory/searchTaskHistory -> TaskProgressDao -> SQLite
TaskPage (tandai selesai) -> setTaskCompleted -> TaskProgressDao.recordCompletion
```

### 4.4 `src/main/java/id/edu/homeschool/ui/design/DataTable.java`

Perubahan: dukungan Live Search berbasis database tanpa menghapus filter lama.

Lokasi kode:
- Baris 47: field `serverSearch`
- Baris 142-144: listener dokumen memanggil `searchChanged()`
- Baris 207-212: `enableServerSearch(...)`
- Baris 214-218: `searchChanged()`
- Baris 224-236: `refresh()` memilih loader biasa atau query server
- Baris 238-243: `applyFilter()` tidak mengulang filter teks jika server search aktif

Halaman yang tidak memanggil `enableServerSearch` tetap memakai pencarian in-memory seperti sebelumnya.

### 4.5 `src/main/java/id/edu/homeschool/ui/TaskPage.java`

Perubahan: mengaktifkan Live Search pada kolom **Cari** di halaman Tugas.

Lokasi kode:
- Baris 36-38: `table.enableServerSearch(...)`
- Baris 39-40: filter kolom Mata pelajaran tetap dipertahankan

### 4.6 `src/main/java/id/edu/homeschool/ui/AppShell.java`

Perubahan: menambah menu **Riwayat tugas**.

Lokasi kode:
- Baris 33: konstanta `HISTORY = "history"`
- Baris 97: `register(HISTORY, new TaskHistoryPage(workspace))`
- Baris 118: item sidebar **Riwayat tugas**

### 4.7 `README.md`

Perubahan: dokumentasi fitur Live Search, transaksi, halaman riwayat, dan hasil test.

---

## 5. Cara Menguji

### 5.1 Menjalankan test otomatis

Dari folder project:

```powershell
.\mvnw.cmd clean test
```

Hasil terakhir:

```text
86 test lulus, 0 gagal, 0 error
```

### 5.2 Menguji Live Search pada halaman Tugas

1. Jalankan aplikasi:

   ```powershell
   .\mvnw.cmd exec:java
   ```

2. Login sebagai pengajar:

   - Email: `rani@demo.test`
   - Password: `DemoGuru2024!`

3. Buka menu **Tugas**.

4. Ketik kata kunci pada kolom **Cari**, misalnya:

   - `matematika`
   - `aljabar`
   - `persamaan`

5. Tabel langsung berubah tanpa menekan tombol.

6. Kosongkan kolom pencarian; semua tugas muncul kembali.

### 5.3 Menguji riwayat dan transaksi

1. Login sebagai siswa:

   - Email: `dimas@demo.test`
   - Password: `DemoSiswa2024!`

2. Buka menu **Tugas**.

3. Pilih satu tugas, lalu klik **Tandai selesai**.

4. Buka menu **Riwayat tugas**.

5. Baris riwayat baru akan tampil dengan waktu, judul tugas, mata pelajaran, aksi, dan catatan.

6. Ketik kata kunci pada kolom **Cari** di halaman riwayat; hasil langsung tersaring.

7. Kosongkan kolom; semua riwayat tampil kembali.

### 5.4 Memeriksa database secara langsung (opsional)

Database berada di:

```text
<user.home>/.homeschooling-learning-system/data/homeschooling.db
```

Query pemeriksaan:

```sql
SELECT * FROM task_progress_history ORDER BY recorded_at DESC;

SELECT id, title, completed FROM tasks;
```

---

## 6. Bukti Rollback

Test `failedMasterUpdateRollsBackTheHistoryRow` membuat trigger SQLite yang sengaja menggagalkan
`UPDATE tasks`. Setelah itu test memastikan:

1. Method `setTaskCompleted` melempar `RepositoryException`.
2. Tidak ada baris tersisa di `task_progress_history`.
3. Kolom `tasks.completed` tidak berubah.

Ini membuktikan bahwa insert riwayat dan update status master berjalan sebagai satu transaksi.

---

## 7. Lokasi Zip

- Versi terbaru: `C:\Users\n\Downloads\Homeschooling_Project-main.zip`
- Backup sebelum perubahan: `C:\Users\n\Downloads\Homeschooling_Project-main_backup.zip`
