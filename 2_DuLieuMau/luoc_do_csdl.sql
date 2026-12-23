-- Lược đồ CSDL SQLite - Ứng dụng Quản lý nhà trọ (Nhóm 8)
-- Sinh tự động từ DbContract.java, giống hệt lược đồ ứng dụng tạo trên điện thoại.
PRAGMA foreign_keys = ON;

CREATE TABLE KhuTro (
    maKhu INTEGER PRIMARY KEY AUTOINCREMENT,
    tenKhu TEXT NOT NULL UNIQUE,
    diaChi TEXT NOT NULL,
    chuTro TEXT,
    sdtChuTro TEXT,
    giaDien INTEGER NOT NULL DEFAULT 0 CHECK (giaDien >= 0),
    giaNuoc INTEGER NOT NULL DEFAULT 0 CHECK (giaNuoc >= 0),
    phiDichVu INTEGER NOT NULL DEFAULT 0 CHECK (phiDichVu >= 0),
    ghiChu TEXT
);

CREATE TABLE PhongTro (
    maPhong INTEGER PRIMARY KEY AUTOINCREMENT,
    maKhu INTEGER NOT NULL REFERENCES KhuTro(maKhu) ON DELETE CASCADE,
    tenPhong TEXT NOT NULL,
    dienTich REAL NOT NULL DEFAULT 0,
    giaThue INTEGER NOT NULL CHECK (giaThue >= 0),
    soNguoiToiDa INTEGER NOT NULL DEFAULT 1,
    trangThai INTEGER NOT NULL DEFAULT 0 CHECK (trangThai IN (0, 1)),
    tenKhach TEXT,
    sdtKhach TEXT,
    cccdKhach TEXT,
    ngayVao TEXT,
    soNguoiO INTEGER NOT NULL DEFAULT 0,
    UNIQUE (maKhu, tenPhong)
);

CREATE TABLE HoaDon (
    maHoaDon INTEGER PRIMARY KEY AUTOINCREMENT,
    maPhong INTEGER NOT NULL REFERENCES PhongTro(maPhong) ON DELETE CASCADE,
    thang INTEGER NOT NULL CHECK (thang BETWEEN 1 AND 12),
    nam INTEGER NOT NULL CHECK (nam >= 2000),
    tenKhach TEXT,
    chiSoDienCu INTEGER NOT NULL DEFAULT 0,
    chiSoDienMoi INTEGER NOT NULL DEFAULT 0,
    chiSoNuocCu INTEGER NOT NULL DEFAULT 0,
    chiSoNuocMoi INTEGER NOT NULL DEFAULT 0,
    donGiaDien INTEGER NOT NULL DEFAULT 0,
    donGiaNuoc INTEGER NOT NULL DEFAULT 0,
    tienPhong INTEGER NOT NULL DEFAULT 0,
    phiDichVu INTEGER NOT NULL DEFAULT 0,
    tongTien INTEGER NOT NULL DEFAULT 0,
    daThanhToan INTEGER NOT NULL DEFAULT 0 CHECK (daThanhToan IN (0, 1)),
    ngayLap TEXT NOT NULL,
    ngayThanhToan TEXT,
    ghiChu TEXT,
    CHECK (chiSoDienMoi >= chiSoDienCu AND chiSoNuocMoi >= chiSoNuocCu),
    UNIQUE (maPhong, thang, nam)
);

CREATE INDEX idx_phongtro_makhu ON PhongTro(maKhu);
CREATE INDEX idx_hoadon_ky ON HoaDon(nam, thang);
