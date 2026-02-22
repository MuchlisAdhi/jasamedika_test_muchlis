# HR System Fullstack (Spring Boot + React)

Aplikasi fullstack untuk manajemen **Pegawai** dan **Presensi** sesuai dokumen test `Test-Fullstack Java-Apps.pdf`.

## Teknologi

- Backend: Java 17, Spring Boot, Spring Security, Spring Data JPA, MySQL
- Frontend: React + TypeScript + Vite
- UI Template Frontend: Datta Able Free React Admin Template
  - Sumber: `https://github.com/codedthemes/datta-able-free-react-admin-template`

## Konfigurasi Database (MySQL)

- DBMS: MySQL
- Database: `hr_system`
- Username: `root`
- Password: kosong
- Konfigurasi datasource aktif di `src/main/resources/application.properties`:
  - `spring.datasource.url=jdbc:mysql://localhost:3306/hr_system?...`
  - `spring.datasource.username=root`
  - `spring.datasource.password=`

## Kepatuhan Aturan Utama

- Tanggal API menggunakan **Epoch second** (bukan millisecond)
- Error business logic menggunakan **HTTP 501** dengan pesan manusiawi
- Error sistem (400/404/500) tetap default framework
- Endpoint non-auth mewajibkan `Authorization: Bearer <token>`

## Struktur Proyek

- `src/main/java/com/jasamedika/hr_system/auth` modul Auth
- `src/main/java/com/jasamedika/hr_system/pegawai` modul Pegawai
- `src/main/java/com/jasamedika/hr_system/presensi` modul Presensi
- `src/main/java/com/jasamedika/hr_system/security` token filter + security config
- `frontend` aplikasi UI React

## Menjalankan Backend

1. Pastikan MySQL sudah berjalan, lalu siapkan user:
   - username: `root`
   - password: kosong
2. Jalankan:
   ```bash
   ./gradlew bootRun
   ```
   Di Windows PowerShell:
   ```powershell
   .\gradlew.bat bootRun
   ```
3. Backend berjalan di `http://localhost:8080`

## Migration dan Seed

### Migration (Schema)

- Aplikasi memakai `spring.jpa.hibernate.ddl-auto=update`.
- Saat backend start, Hibernate otomatis membuat/mengubah tabel di database `hr_system`.
- Jika ingin reset schema dari awal:
1. Drop database:
   ```sql
   DROP DATABASE IF EXISTS hr_system;
   ```
2. Start ulang backend, database dan tabel akan dibuat lagi otomatis.

### Seed (Master Data)

- Seed dijalankan oleh `src/main/java/com/jasamedika/hr_system/bootstrap/MasterDataSeeder.java`.
- Data yang di-seed: jabatan, departemen, unit kerja, pendidikan, jenis kelamin, status absen.
- Seeder bersifat aman untuk restart karena cek `count()` dulu sebelum insert.
- Data admin perusahaan dibuat lewat endpoint:
  - `POST /api/auth/init-data`

## Menjalankan Frontend

1. Masuk folder frontend:
   ```bash
   cd frontend
   ```
2. Install dependency:
   ```bash
   npm install
   ```
3. Jalankan dev server:
   ```bash
   npm run dev
   ```
4. Frontend berjalan di `http://localhost:5173`

Opsional ubah base URL API frontend via env:

```bash
VITE_API_BASE_URL=http://localhost:8080
```

## Endpoint Utama

### AUTH

- `POST /api/auth/init-data`
- `POST /api/auth/login`
- `POST /api/auth/ubah-password-sendiri`

### PEGAWAI

- `GET /api/pegawai/combo/jabatan`
- `GET /api/pegawai/combo/departemen`
- `GET /api/pegawai/combo/unit-kerja`
- `GET /api/pegawai/combo/pendidikan`
- `GET /api/pegawai/combo/jenis-kelamin`
- `GET /api/pegawai/combo/departemen-hrd`
- `GET /api/pegawai/daftar`
- `POST /pegawai/admin-tambah-pegawai`
- `POST /pegawai/admin-ubah-pegawai`
- `POST /pegawai/admin-ubah-photo`
- `POST /pegawai/ubah-photo`

### PRESENSI

- `GET /presensi/combo/status-absen`
- `GET /presensi/daftar/admin`
- `GET /presensi/daftar/pegawai`
- `GET /presensi/in`
- `GET /presensi/out`
- `POST /presensi/abseni`

## Catatan Packaging Submission (RAR/7zip)

Sesuai instruksi PDF test:

1. Siapkan dokumen penjelasan aplikasi (alasan pemilihan stack, arsitektur, cara instalasi, cara running)
2. Sertakan dokumen `docs/SUBMISSION-REPORT.pdf`
3. Sertakan source code backend + frontend
4. Sertakan screenshot UI utama (Login, Dashboard, Pegawai, Presensi)
5. Kompres seluruh artefak menjadi `.7z` atau `.rar`
6. Upload ke Google Drive

## Verifikasi yang Sudah Dijalankan

- Backend test/compile: `./gradlew test` (success)
- Frontend build: `npm run build` (success)
### Catatan Presensi Tambahan

- Endpoint `POST /presensi/abseni` sekarang mendukung field `keterangan`.
- `keterangan` **wajib** diisi untuk status `Izin`, `Sakit`, dan `Cuti`.
- Data `keterangan` ditampilkan pada daftar presensi pegawai dan admin.

