CREATE DATABASE IF NOT EXISTS dogunun_kizlari
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE dogunun_kizlari;

CREATE TABLE IF NOT EXISTS uygulama_verisi (
    anahtar VARCHAR(100) PRIMARY KEY,
    deger LONGTEXT NOT NULL,
    guncelleme_tarihi TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS urunler (
    id INT PRIMARY KEY,
    ad VARCHAR(200) NOT NULL,
    kategori VARCHAR(120),
    fiyat DECIMAL(10,2) NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    puan INT DEFAULT 0,
    satis_sayisi INT DEFAULT 0,
    rozet VARCHAR(100),
    aciklama TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS kullanicilar (
    id VARCHAR(64) PRIMARY KEY,
    ad_soyad VARCHAR(150),
    kullanici_adi VARCHAR(100),
    eposta VARCHAR(150),
    puan INT DEFAULT 0,
    cuzdan DECIMAL(10,2) DEFAULT 0.00,
    telefon VARCHAR(40),
    adres TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS siparisler (
    id VARCHAR(64) PRIMARY KEY,
    musteri_id VARCHAR(64),
    musteri_adi VARCHAR(150),
    tarih VARCHAR(64),
    odeme_yontemi VARCHAR(100),
    ara_toplam DECIMAL(10,2) DEFAULT 0.00,
    kupon_kodu VARCHAR(50),
    toplam DECIMAL(10,2) DEFAULT 0.00,
    durum VARCHAR(50),
    teslimat_bilgisi TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS siparis_kalemleri (
    id INT AUTO_INCREMENT PRIMARY KEY,
    siparis_id VARCHAR(64) NOT NULL,
    urun_id INT,
    urun_adi VARCHAR(200),
    adet INT NOT NULL DEFAULT 1,
    birim_fiyat DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_siparis_kalemleri_siparis
        FOREIGN KEY (siparis_id) REFERENCES siparisler(id)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS kuponlar (
    id VARCHAR(64) PRIMARY KEY,
    kod VARCHAR(50) NOT NULL,
    tur VARCHAR(30),
    deger DECIMAL(10,2) DEFAULT 0.00,
    min_sepet DECIMAL(10,2) DEFAULT 0.00,
    maks_kullanim INT DEFAULT 1,
    kullanim_sayisi INT DEFAULT 0,
    aktif BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS kampanyalar (
    id VARCHAR(64) PRIMARY KEY,
    baslik VARCHAR(200) NOT NULL,
    indirim_yuzdesi INT DEFAULT 0,
    odul_urun_id INT,
    aktif BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
