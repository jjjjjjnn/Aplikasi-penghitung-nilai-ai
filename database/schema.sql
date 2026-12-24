CREATE DATABASE IF NOT EXISTS db_penghitung_nilai;
USE db_penghitung_nilai;

-- 1. Tabel Users (Guru / Admin)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    role ENUM('admin', 'guru') DEFAULT 'guru',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Tabel Ujian
CREATE TABLE IF NOT EXISTS ujian (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    nama_ujian VARCHAR(100) NOT NULL,
    mata_pelajaran VARCHAR(100) NOT NULL,
    jumlah_soal INT NOT NULL,
    tanggal_ujian DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 3. Tabel Kunci Jawaban
CREATE TABLE IF NOT EXISTS kunci_jawaban (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ujian_id INT NOT NULL,
    nomor_soal INT NOT NULL,
    jawaban_benar CHAR(1) NOT NULL,
    bobot INT DEFAULT 1,
    UNIQUE KEY unique_soal (ujian_id, nomor_soal),
    FOREIGN KEY (ujian_id) REFERENCES ujian(id) ON DELETE CASCADE
);

-- 4. Tabel Hasil Scan (Rekap Nilai per Siswa)
CREATE TABLE IF NOT EXISTS hasil_scan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ujian_id INT NOT NULL,
    nama_siswa VARCHAR(100) NOT NULL,
    nisn VARCHAR(30),
    jumlah_benar INT DEFAULT 0,
    jumlah_salah INT DEFAULT 0,
    nilai_akhir DECIMAL(5,2) DEFAULT 0.00,
    path_gambar VARCHAR(255),
    scanned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ujian_id) REFERENCES ujian(id) ON DELETE CASCADE
);

-- 5. Tabel Detail Jawaban (Perbandingan Jawaban Siswa vs Kunci)
CREATE TABLE IF NOT EXISTS detail_jawaban (
    id INT AUTO_INCREMENT PRIMARY KEY,
    hasil_scan_id INT NOT NULL,
    nomor_soal INT NOT NULL,
    jawaban_siswa CHAR(1),
    is_benar BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (hasil_scan_id) REFERENCES hasil_scan(id) ON DELETE CASCADE
);

-- Data awal admin/guru untuk tes login
INSERT IGNORE INTO users (username, password, nama_lengkap, role)
VALUES ('admin', 'admin123', 'Administrator', 'admin');