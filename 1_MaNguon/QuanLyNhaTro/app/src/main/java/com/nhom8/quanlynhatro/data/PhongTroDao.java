package com.nhom8.quanlynhatro.data;

import static com.nhom8.quanlynhatro.data.DbContract.*;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.nhom8.quanlynhatro.model.PhongTro;

import java.util.ArrayList;
import java.util.List;

/** Truy cập dữ liệu bảng PhongTro (gồm cả thông tin khách thuê). */
public class PhongTroDao extends BaseDao {

    /** Giá trị lọc "tất cả" cho tham số trạng thái. */
    public static final int LOC_TAT_CA = -1;

    private static final String SQL_CHON =
            "SELECT p.*, k." + KT_TEN_KHU + " FROM " + TB_PHONG_TRO + " p "
            + "JOIN " + TB_KHU_TRO + " k ON p." + PT_MA_KHU + " = k." + KT_MA_KHU;

    public PhongTroDao(Context context) {
        super(context);
    }

    /**
     * Tìm phòng theo điều kiện.
     * @param maKhu     mã khu, truyền 0 để lấy mọi khu
     * @param trangThai 0 = trống, 1 = đã thuê, LOC_TAT_CA = tất cả
     * @param tuKhoa    tìm theo tên phòng / tên khách / SĐT khách (có thể null)
     */
    public List<PhongTro> timKiem(int maKhu, int trangThai, String tuKhoa) {
        StringBuilder sql = new StringBuilder(SQL_CHON).append(" WHERE 1 = 1");
        List<String> thamSo = new ArrayList<>();
        if (maKhu > 0) {
            sql.append(" AND p.").append(PT_MA_KHU).append(" = ?");
            thamSo.add(String.valueOf(maKhu));
        }
        if (trangThai != LOC_TAT_CA) {
            sql.append(" AND p.").append(PT_TRANG_THAI).append(" = ?");
            thamSo.add(String.valueOf(trangThai));
        }
        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            String like = "%" + tuKhoa.trim() + "%";
            sql.append(" AND (p.").append(PT_TEN_PHONG).append(" LIKE ? OR p.").append(PT_TEN_KHACH)
               .append(" LIKE ? OR p.").append(PT_SDT_KHACH).append(" LIKE ?)");
            thamSo.add(like);
            thamSo.add(like);
            thamSo.add(like);
        }
        sql.append(" ORDER BY k.").append(KT_TEN_KHU).append(", p.").append(PT_TEN_PHONG);

        List<PhongTro> ds = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(sql.toString(), thamSo.toArray(new String[0]))) {
            while (c.moveToNext()) ds.add(docCursor(c));
        }
        return ds;
    }

    /** Danh sách phòng đang cho thuê (để chọn khi lập hóa đơn). */
    public List<PhongTro> getPhongDangThue() {
        return timKiem(0, PhongTro.TRANG_THAI_DA_THUE, null);
    }

    public PhongTro getById(int maPhong) {
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(
                SQL_CHON + " WHERE p." + PT_MA_PHONG + " = ?", new String[]{String.valueOf(maPhong)})) {
            return c.moveToFirst() ? docCursor(c) : null;
        }
    }

    /** Trong cùng một khu không được có hai phòng trùng tên. */
    public boolean tonTaiTenPhong(int maKhu, String tenPhong, int boQuaMaPhong) {
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT 1 FROM " + TB_PHONG_TRO + " WHERE " + PT_MA_KHU + " = ? AND "
                        + PT_TEN_PHONG + " = ? COLLATE NOCASE AND " + PT_MA_PHONG + " <> ?",
                new String[]{String.valueOf(maKhu), tenPhong.trim(), String.valueOf(boQuaMaPhong)})) {
            return c.moveToFirst();
        }
    }

    public long insert(PhongTro p) {
        return dbHelper.getWritableDatabase().insert(TB_PHONG_TRO, null, taoValues(p));
    }

    public int update(PhongTro p) {
        return dbHelper.getWritableDatabase().update(TB_PHONG_TRO, taoValues(p),
                PT_MA_PHONG + " = ?", new String[]{String.valueOf(p.getMaPhong())});
    }

    public int delete(int maPhong) {
        return dbHelper.getWritableDatabase().delete(TB_PHONG_TRO,
                PT_MA_PHONG + " = ?", new String[]{String.valueOf(maPhong)});
    }

    /** Số hóa đơn của phòng (để cảnh báo trước khi xóa). */
    public int demHoaDon(int maPhong) {
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TB_HOA_DON + " WHERE " + HD_MA_PHONG + " = ?",
                new String[]{String.valueOf(maPhong)})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    /** Trả về mảng {tổng số phòng, số phòng đang thuê}. */
    public int[] thongKe() {
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*), COALESCE(SUM(" + PT_TRANG_THAI + "), 0) FROM " + TB_PHONG_TRO, null)) {
            if (c.moveToFirst()) return new int[]{c.getInt(0), c.getInt(1)};
            return new int[]{0, 0};
        }
    }

    private ContentValues taoValues(PhongTro p) {
        ContentValues v = new ContentValues();
        v.put(PT_MA_KHU, p.getMaKhu());
        v.put(PT_TEN_PHONG, p.getTenPhong().trim());
        v.put(PT_DIEN_TICH, p.getDienTich());
        v.put(PT_GIA_THUE, p.getGiaThue());
        v.put(PT_SO_NGUOI_TOI_DA, p.getSoNguoiToiDa());
        v.put(PT_TRANG_THAI, p.getTrangThai());
        v.put(PT_TEN_KHACH, rongThanhNull(p.getTenKhach()));
        v.put(PT_SDT_KHACH, rongThanhNull(p.getSdtKhach()));
        v.put(PT_CCCD_KHACH, rongThanhNull(p.getCccdKhach()));
        v.put(PT_NGAY_VAO, rongThanhNull(p.getNgayVao()));
        v.put(PT_SO_NGUOI_O, p.getSoNguoiO());
        return v;
    }

    private PhongTro docCursor(Cursor c) {
        PhongTro p = new PhongTro();
        p.setMaPhong(getInt(c, PT_MA_PHONG));
        p.setMaKhu(getInt(c, PT_MA_KHU));
        p.setTenPhong(getString(c, PT_TEN_PHONG));
        p.setDienTich(getDouble(c, PT_DIEN_TICH));
        p.setGiaThue(getLong(c, PT_GIA_THUE));
        p.setSoNguoiToiDa(getInt(c, PT_SO_NGUOI_TOI_DA));
        p.setTrangThai(getInt(c, PT_TRANG_THAI));
        p.setTenKhach(getString(c, PT_TEN_KHACH));
        p.setSdtKhach(getString(c, PT_SDT_KHACH));
        p.setCccdKhach(getString(c, PT_CCCD_KHACH));
        p.setNgayVao(getString(c, PT_NGAY_VAO));
        p.setSoNguoiO(getInt(c, PT_SO_NGUOI_O));
        p.setTenKhu(getString(c, KT_TEN_KHU));
        return p;
    }
}
