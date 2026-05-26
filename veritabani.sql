-- Hastane Otomasyon Sistemi - Veritabanı Kurulum Scripti


CREATE DATABASE IF NOT EXISTS HastaneOtomasyonDB
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_turkish_ci;

USE HastaneOtomasyonDB;

-- Kullanıcılar tablosu
CREATE TABLE IF NOT EXISTS Users (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100)  NOT NULL,
    email      VARCHAR(150)  NOT NULL UNIQUE,
    password   VARCHAR(255)  NOT NULL,
    role       ENUM('HASTA', 'DOKTOR', 'ADMIN') NOT NULL DEFAULT 'HASTA',
    department VARCHAR(100)  NULL,
    created_at TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- Randevular tablosu
CREATE TABLE IF NOT EXISTS Appointments (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    hasta_id         INT          NOT NULL,
    doctor_id        INT          NOT NULL,
    appointment_date DATE         NOT NULL,
    appointment_time TIME         NOT NULL,
    status           ENUM('AKTIF','IPTAL','TAMAMLANDI') NOT NULL DEFAULT 'AKTIF',
    prescription     TEXT         NULL,
    created_at       TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (hasta_id)  REFERENCES Users(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES Users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_turkish_ci;

-- Örnek veriler
INSERT IGNORE INTO Users (name, email, password, role, department) VALUES
('Admin Kullanıcı',  'admin@hastane.com',   'admin123',  'ADMIN',  NULL),
('Dr. Ahmet Yılmaz', 'ahmet@hastane.com',   'doktor123', 'DOKTOR', 'Kardiyoloji'),
('Dr. Ayşe Kaya',    'ayse@hastane.com',    'doktor123', 'DOKTOR', 'Dahiliye'),
('Dr. Mehmet Demir', 'mehmet@hastane.com',  'doktor123', 'DOKTOR', 'Nöroloji'),
('Hasta Kullanıcı',  'hasta@hastane.com',   'hasta123',  'HASTA',  NULL);

SELECT 'Veritabanı başarıyla oluşturuldu!' AS Mesaj;
SELECT CONCAT(role, ': ', COUNT(*)) AS Istatistik FROM Users GROUP BY role;
