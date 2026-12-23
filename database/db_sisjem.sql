CREATE DATABASE IF NOT EXISTS db_sisjem
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_sisjem;

CREATE TABLE IF NOT EXISTS rayon (
  id_rayon INT AUTO_INCREMENT PRIMARY KEY,
  nama_rayon VARCHAR(50) NOT NULL UNIQUE,
  keterangan TEXT,
  id_koordinator INT NULL,
  id_sekretaris INT NULL,
  id_bendahara INT NULL
);

CREATE TABLE IF NOT EXISTS keluarga (
  id_keluarga INT AUTO_INCREMENT PRIMARY KEY,
  no_kk VARCHAR(30) UNIQUE,
  kepala_keluarga VARCHAR(100) NOT NULL,
  alamat TEXT,
  id_rayon INT NOT NULL,
  CONSTRAINT fk_keluarga_rayon FOREIGN KEY (id_rayon)
    REFERENCES rayon(id_rayon)
);

CREATE TABLE IF NOT EXISTS jemaat (
  id_jemaat INT AUTO_INCREMENT PRIMARY KEY,
  nik VARCHAR(16) UNIQUE,
  nama_jemaat VARCHAR(100) NOT NULL,
  jenis_kelamin ENUM('Laki-laki','Perempuan') NOT NULL,
  tempat_lahir VARCHAR(100),
  tanggal_lahir DATE,
  status_perkawinan VARCHAR(30),
  pendidikan VARCHAR(50),
  pekerjaan VARCHAR(100),
  no_hp VARCHAR(20),
  id_keluarga INT,
  CONSTRAINT fk_jemaat_keluarga FOREIGN KEY (id_keluarga)
    REFERENCES keluarga(id_keluarga) ON DELETE SET NULL
);

-- Pengurus rayon dipilih dari data jemaat yang sudah terdaftar.
-- Relasi ditambahkan setelah tabel jemaat dibuat.
ALTER TABLE rayon
  ADD CONSTRAINT fk_rayon_koordinator FOREIGN KEY (id_koordinator) REFERENCES jemaat(id_jemaat) ON DELETE SET NULL,
  ADD CONSTRAINT fk_rayon_sekretaris FOREIGN KEY (id_sekretaris) REFERENCES jemaat(id_jemaat) ON DELETE SET NULL,
  ADD CONSTRAINT fk_rayon_bendahara FOREIGN KEY (id_bendahara) REFERENCES jemaat(id_jemaat) ON DELETE SET NULL;

CREATE TABLE IF NOT EXISTS pengguna (
  id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash CHAR(64) NOT NULL,
  role ENUM('ADMIN_UTAMA','ADMIN_RAYON') NOT NULL,
  id_rayon INT NULL,
  CONSTRAINT fk_pengguna_rayon FOREIGN KEY (id_rayon)
    REFERENCES rayon(id_rayon)
);

INSERT IGNORE INTO rayon(nama_rayon) VALUES
('Rayon 1'),('Rayon 2'),('Rayon 3'),('Rayon 4'),('Rayon 5'),
('Rayon 6'),('Rayon 7'),('Rayon 8'),('Rayon 9'),('Rayon 10');

-- Password awal kedua akun: admin123
-- Password disimpan sebagai SHA-256, bukan teks biasa.
INSERT IGNORE INTO pengguna(username,password_hash,role,id_rayon)
VALUES
('admin', SHA2('admin123',256), 'ADMIN_UTAMA', NULL),
('rayon1', SHA2('admin123',256), 'ADMIN_RAYON', 1);
