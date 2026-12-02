-- CSDL tham khao cho giai doan hoan thien MySQL.
CREATE DATABASE IF NOT EXISTS sotay_congthuc
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sotay_congthuc;

CREATE TABLE IF NOT EXISTS DanhMuc (
    MaDanhMuc INT AUTO_INCREMENT PRIMARY KEY,
    TenDanhMuc VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS MonAn (
    MaMonAn INT AUTO_INCREMENT PRIMARY KEY,
    TenMonAn VARCHAR(200) NOT NULL,
    MaDanhMuc INT NOT NULL,
    ThoiGianNau INT NOT NULL DEFAULT 0,
    DoKho VARCHAR(30),
    DuongDanHinhAnh VARCHAR(500),
    YeuThich BOOLEAN NOT NULL DEFAULT FALSE,
    CacBuoc TEXT,
    CONSTRAINT fk_monan_danhmuc FOREIGN KEY (MaDanhMuc)
      REFERENCES DanhMuc(MaDanhMuc)
      ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS NguyenLieu (
    MaNguyenLieu INT AUTO_INCREMENT PRIMARY KEY,
    TenNguyenLieu VARCHAR(150) NOT NULL,
    DonVi VARCHAR(50) NOT NULL DEFAULT '',
    UNIQUE KEY uq_nguyenlieu_ten_donvi (TenNguyenLieu, DonVi)
);

CREATE TABLE IF NOT EXISTS ChiTietNguyenLieu (
    MaMonAn INT NOT NULL,
    MaNguyenLieu INT NOT NULL,
    SoLuong DECIMAL(12,3) NULL,
    GhiChuSoLuong VARCHAR(80),
    PRIMARY KEY (MaMonAn, MaNguyenLieu),
    CONSTRAINT fk_ctnl_monan FOREIGN KEY (MaMonAn)
      REFERENCES MonAn(MaMonAn) ON DELETE CASCADE,
    CONSTRAINT fk_ctnl_nguyenlieu FOREIGN KEY (MaNguyenLieu)
      REFERENCES NguyenLieu(MaNguyenLieu) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS DanhSachDiCho (
    MaDong INT AUTO_INCREMENT PRIMARY KEY,
    TenNguyenLieu VARCHAR(150) NOT NULL,
    SoLuong DECIMAL(12,3) NULL,
    DonVi VARCHAR(50) NOT NULL DEFAULT '',
    DaMua BOOLEAN NOT NULL DEFAULT FALSE,
    NgayTao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT IGNORE INTO DanhMuc (TenDanhMuc) VALUES
('Món mặn'), ('Món canh'), ('Món chay'), ('Món tráng miệng'), ('Ăn vặt');
