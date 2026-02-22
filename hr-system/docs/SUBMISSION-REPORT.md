# Submission Report - HR System

## 1. Ringkasan Solusi

- Nama aplikasi: HR System (Pegawai & Presensi)
- Backend: Java Spring Boot + Spring Security + Spring Data JPA
- Frontend: React + TypeScript + Vite
- UI Template Frontend: Datta Able Free React Admin Template  
  Sumber: `https://github.com/codedthemes/datta-able-free-react-admin-template`
- Database: MySQL (`hr_system`)

## 2. Konfigurasi Database (MySQL)

- DBMS: MySQL
- Nama database: `hr_system`
- Username: `root`
- Password: kosong
- Konfigurasi aktif berada di `src/main/resources/application.properties`:
  - `spring.datasource.url=jdbc:mysql://localhost:3306/hr_system?...`
  - `spring.datasource.username=root`
  - `spring.datasource.password=`

## 3. Alasan Penggunaan Teknologi

- Spring Boot: membangun REST API modular dengan konfigurasi cepat
- Spring Security: implementasi token auth untuk endpoint terproteksi
- React + TypeScript: komponen UI terstruktur, maintainable, dan scalable
- Datta Able Template: mempercepat implementasi UI admin yang konsisten
- MySQL: sesuai kebutuhan persistent relational database untuk data HR

## 4. Arsitektur Singkat

- `auth`: init data awal perusahaan, login, ubah password sendiri
- `pegawai`: combo master, daftar, tambah/ubah pegawai, ubah foto
- `presensi`: check-in, check-out, izin/sakit/cuti, riwayat absensi
- `security`: JWT/Bearer filter, endpoint protection, handler auth/access
- `common`: business exception (HTTP 501) dan util konversi epoch second

## 5. Cara Menjalankan Aplikasi

### Backend

```bash
./gradlew bootRun
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

## 6. Bukti Kepatuhan Requirement

- Format tanggal API menggunakan epoch second (detik)
- Business error menggunakan HTTP `501` dengan pesan human-readable
- Status `400/404/500` dipakai untuk error sistem/akses yang tidak valid
- Endpoint non-auth mewajibkan header `Authorization: Bearer <token>`
- UI frontend menggunakan React dan template Datta Able

## 7. Screenshot yang Disertakan

- Halaman Login
- Halaman Dashboard
- Halaman Manajemen Pegawai (List, Detail, Edit, Ubah Foto)
- Halaman Presensi (Check-In/Out, Izin, Riwayat)

## 8. Cara Packaging Submission

- Sertakan:
  - Source code backend
  - Source code frontend
  - Dokumen `SUBMISSION-REPORT.pdf`
  - Screenshot aplikasi
- Kompres menjadi `.rar` atau `.7z`
- Upload ke Google Drive sesuai instruksi soal
