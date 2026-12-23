package com.nhom8.quanlynhatro.data;

/**
 * Định nghĩa tên bảng, tên cột và câu lệnh tạo bảng của CSDL.
 * Gom về một chỗ để tránh gõ sai tên cột ở các lớp DAO.
 * Lớp này không phụ thuộc Android (có thể in ra lược đồ để kiểm tra).
 */
public final class DbContract {

    private DbContract() {
    }

    public static final String DB_NAME = "quanlynhatro.db";
    public static final int DB_VERSION = 1;

    // ---------------------- Bảng KhuTro ----------------------
    public static final String TB_KHU_TRO = "KhuTro";
    public static final String KT_MA_KHU = "maKhu";
    public static final String KT_TEN_KHU = "tenKhu";
    public static final String KT_DIA_CHI = "diaChi";
    public static final String KT_CHU_TRO = "chuTro";
    public static final String KT_SDT_CHU_TRO = "sdtChuTro";
    public static final String KT_GIA_DIEN = "giaDien";
    public static final String KT_GIA_NUOC = "giaNuoc";
    public static final String KT_PHI_DICH_VU = "phiDichVu";
    public static final String KT_GHI_CHU = "ghiChu";

    // ---------------------- Bảng PhongTro ----------------------
    public static final String TB_PHONG_TRO = "PhongTro";
    public static final String PT_MA_PHONG = "maPhong";
    public static final String PT_MA_KHU = "maKhu";
    public static final String PT_TEN_PHONG = "tenPhong";
    public static final String PT_DIEN_TICH = "dienTich";
    public static final String PT_GIA_THUE = "giaThue";
    public static final String PT_SO_NGUOI_TOI_DA = "soNguoiToiDa";
    public static final String PT_TRANG_THAI = "trangThai";
    public static final String PT_TEN_KHACH = "tenKhach";
    public static final String PT_SDT_KHACH = "sdtKhach";
    public static final String PT_CCCD_KHACH = "cccdKhach";
    public static final String PT_NGAY_VAO = "ngayVao";
    public static final String PT_SO_NGUOI_O = "soNguoiO";

    // ---------------------- Bảng HoaDon ----------------------
    public static final String TB_HOA_DON = "HoaDon";
    public static final String HD_MA_HOA_DON = "maHoaDon";
    public static final String HD_MA_PHONG = "maPhong";
    public static final String HD_THANG = "thang";
    public static final String HD_NAM = "nam";
    public static final String HD_TEN_KHACH = "tenKhach";
    public static final String HD_DIEN_CU = "chiSoDienCu";
    public static final String HD_DIEN_MOI = "chiSoDienMoi";
    public static final String HD_NUOC_CU = "chiSoNuocCu";
    public static final String HD_NUOC_MOI = "chiSoNuocMoi";
    public static final String HD_DON_GIA_DIEN = "donGiaDien";
    public static final String HD_DON_GIA_NUOC = "donGiaNuoc";
    public static final String HD_TIEN_PHONG = "tienPhong";
    public static final String HD_PHI_DICH_VU = "phiDichVu";
    public static final String HD_TONG_TIEN = "tongTien";
    public static final String HD_DA_THANH_TOAN = "daThanhToan";
    public static final String HD_NGAY_LAP = "ngayLap";
    public static final String HD_NGAY_THANH_TOAN = "ngayThanhToan";
    public static final String HD_GHI_CHU = "ghiChu";

    // ---------------------- Câu lệnh tạo bảng ----------------------

    public static final String SQL_TAO_BANG_KHU_TRO =
            "CREATE TABLE " + TB_KHU_TRO + " ("
            + KT_MA_KHU + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + KT_TEN_KHU + " TEXT NOT NULL UNIQUE, "
            + KT_DIA_CHI + " TEXT NOT NULL, "
            + KT_CHU_TRO + " TEXT, "
            + KT_SDT_CHU_TRO + " TEXT, "
            + KT_GIA_DIEN + " INTEGER NOT NULL DEFAULT 0 CHECK (" + KT_GIA_DIEN + " >= 0), "
            + KT_GIA_NUOC + " INTEGER NOT NULL DEFAULT 0 CHECK (" + KT_GIA_NUOC + " >= 0), "
            + KT_PHI_DICH_VU + " INTEGER NOT NULL DEFAULT 0 CHECK (" + KT_PHI_DICH_VU + " >= 0), "
            + KT_GHI_CHU + " TEXT)";

    public static final String SQL_TAO_BANG_PHONG_TRO =
            "CREATE TABLE " + TB_PHONG_TRO + " ("
            + PT_MA_PHONG + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + PT_MA_KHU + " INTEGER NOT NULL REFERENCES " + TB_KHU_TRO + "(" + KT_MA_KHU + ") ON DELETE CASCADE, "
            + PT_TEN_PHONG + " TEXT NOT NULL, "
            + PT_DIEN_TICH + " REAL NOT NULL DEFAULT 0, "
            + PT_GIA_THUE + " INTEGER NOT NULL CHECK (" + PT_GIA_THUE + " >= 0), "
            + PT_SO_NGUOI_TOI_DA + " INTEGER NOT NULL DEFAULT 1, "
            + PT_TRANG_THAI + " INTEGER NOT NULL DEFAULT 0 CHECK (" + PT_TRANG_THAI + " IN (0, 1)), "
            + PT_TEN_KHACH + " TEXT, "
            + PT_SDT_KHACH + " TEXT, "
            + PT_CCCD_KHACH + " TEXT, "
            + PT_NGAY_VAO + " TEXT, "
            + PT_SO_NGUOI_O + " INTEGER NOT NULL DEFAULT 0, "
            + "UNIQUE (" + PT_MA_KHU + ", " + PT_TEN_PHONG + "))";

    public static final String SQL_TAO_BANG_HOA_DON =
            "CREATE TABLE " + TB_HOA_DON + " ("
            + HD_MA_HOA_DON + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + HD_MA_PHONG + " INTEGER NOT NULL REFERENCES " + TB_PHONG_TRO + "(" + PT_MA_PHONG + ") ON DELETE CASCADE, "
            + HD_THANG + " INTEGER NOT NULL CHECK (" + HD_THANG + " BETWEEN 1 AND 12), "
            + HD_NAM + " INTEGER NOT NULL CHECK (" + HD_NAM + " >= 2000), "
            + HD_TEN_KHACH + " TEXT, "
            + HD_DIEN_CU + " INTEGER NOT NULL DEFAULT 0, "
            + HD_DIEN_MOI + " INTEGER NOT NULL DEFAULT 0, "
            + HD_NUOC_CU + " INTEGER NOT NULL DEFAULT 0, "
            + HD_NUOC_MOI + " INTEGER NOT NULL DEFAULT 0, "
            + HD_DON_GIA_DIEN + " INTEGER NOT NULL DEFAULT 0, "
            + HD_DON_GIA_NUOC + " INTEGER NOT NULL DEFAULT 0, "
            + HD_TIEN_PHONG + " INTEGER NOT NULL DEFAULT 0, "
            + HD_PHI_DICH_VU + " INTEGER NOT NULL DEFAULT 0, "
            + HD_TONG_TIEN + " INTEGER NOT NULL DEFAULT 0, "
            + HD_DA_THANH_TOAN + " INTEGER NOT NULL DEFAULT 0 CHECK (" + HD_DA_THANH_TOAN + " IN (0, 1)), "
            + HD_NGAY_LAP + " TEXT NOT NULL, "
            + HD_NGAY_THANH_TOAN + " TEXT, "
            + HD_GHI_CHU + " TEXT, "
            + "CHECK (" + HD_DIEN_MOI + " >= " + HD_DIEN_CU + " AND " + HD_NUOC_MOI + " >= " + HD_NUOC_CU + "), "
            + "UNIQUE (" + HD_MA_PHONG + ", " + HD_THANG + ", " + HD_NAM + "))";

    /** Chỉ mục giúp lọc phòng theo khu và lọc hóa đơn theo kỳ nhanh hơn. */
    public static final String[] SQL_TAO_CHI_MUC = {
            "CREATE INDEX idx_phongtro_makhu ON " + TB_PHONG_TRO + "(" + PT_MA_KHU + ")",
            "CREATE INDEX idx_hoadon_ky ON " + TB_HOA_DON + "(" + HD_NAM + ", " + HD_THANG + ")"
    };

    /** Thứ tự tạo bảng: bảng cha trước, bảng con sau (vì có khóa ngoại). */
    public static final String[] SQL_TAO_BANG = {
            SQL_TAO_BANG_KHU_TRO,
            SQL_TAO_BANG_PHONG_TRO,
            SQL_TAO_BANG_HOA_DON
    };

    /** In lược đồ ra màn hình (dùng khi kiểm tra ngoài Android). */
    public static void main(String[] args) {
        for (String s : SQL_TAO_BANG) System.out.println(s + ";");
        for (String s : SQL_TAO_CHI_MUC) System.out.println(s + ";");
    }
}
