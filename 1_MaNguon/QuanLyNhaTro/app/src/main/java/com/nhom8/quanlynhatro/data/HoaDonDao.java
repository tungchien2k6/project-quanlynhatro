package com.nhom8.quanlynhatro.data;

import static com.nhom8.quanlynhatro.data.DbContract.*;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.nhom8.quanlynhatro.model.HoaDon;
import com.nhom8.quanlynhatro.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

/** Truy cập dữ liệu bảng HoaDon, kèm các truy vấn thống kê. */
public class HoaDonDao extends BaseDao {

    public static final int LOC_TAT_CA = -1;

    /** JOIN 3 bảng để có đủ thông tin phòng, khu khi hiển thị và xuất hóa đơn. */
    private static final String SQL_CHON =
            "SELECT h.*, p." + PT_TEN_PHONG + ", k." + KT_TEN_KHU + ", k." + KT_DIA_CHI
            + ", k." + KT_CHU_TRO + ", k." + KT_SDT_CHU_TRO
            + " FROM " + TB_HOA_DON + " h"
            + " JOIN " + TB_PHONG_TRO + " p ON h." + HD_MA_PHONG + " = p." + PT_MA_PHONG
            + " JOIN " + TB_KHU_TRO + " k ON p." + PT_MA_KHU + " = k." + KT_MA_KHU;

    public HoaDonDao(Context context) {
        super(context);
    }

    /**
     * Lọc hóa đơn.
     * @param thang     1..12, hoặc 0 để lấy mọi tháng
     * @param nam       năm, hoặc 0 để lấy mọi năm
     * @param trangThai 0 = chưa thanh toán, 1 = đã thanh toán, LOC_TAT_CA = tất cả
     */
    public List<HoaDon> timKiem(int thang, int nam, int trangThai) {
        StringBuilder sql = new StringBuilder(SQL_CHON).append(" WHERE 1 = 1");
        List<String> thamSo = new ArrayList<>();
        if (thang > 0) {
            sql.append(" AND h.").append(HD_THANG).append(" = ?");
            thamSo.add(String.valueOf(thang));
        }
        if (nam > 0) {
            sql.append(" AND h.").append(HD_NAM).append(" = ?");
            thamSo.add(String.valueOf(nam));
        }
        if (trangThai != LOC_TAT_CA) {
            sql.append(" AND h.").append(HD_DA_THANH_TOAN).append(" = ?");
            thamSo.add(String.valueOf(trangThai));
        }
        sql.append(" ORDER BY h.").append(HD_NAM).append(" DESC, h.").append(HD_THANG)
           .append(" DESC, k.").append(KT_TEN_KHU).append(", p.").append(PT_TEN_PHONG);

        List<HoaDon> ds = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(sql.toString(), thamSo.toArray(new String[0]))) {
            while (c.moveToNext()) ds.add(docCursor(c));
        }
        return ds;
    }

    public HoaDon getById(int maHoaDon) {
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(
                SQL_CHON + " WHERE h." + HD_MA_HOA_DON + " = ?", new String[]{String.valueOf(maHoaDon)})) {
            return c.moveToFirst() ? docCursor(c) : null;
        }
    }

    /** Mỗi phòng chỉ có một hóa đơn cho mỗi tháng/năm. */
    public boolean tonTai(int maPhong, int thang, int nam, int boQuaMaHoaDon) {
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT 1 FROM " + TB_HOA_DON + " WHERE " + HD_MA_PHONG + " = ? AND " + HD_THANG + " = ? AND "
                        + HD_NAM + " = ? AND " + HD_MA_HOA_DON + " <> ?",
                new String[]{String.valueOf(maPhong), String.valueOf(thang), String.valueOf(nam),
                        String.valueOf(boQuaMaHoaDon)})) {
            return c.moveToFirst();
        }
    }

    /**
     * Hóa đơn gần nhất TRƯỚC kỳ (thang, nam) của một phòng.
     * Dùng để tự điền chỉ số cũ = chỉ số mới của kỳ trước.
     */
    public HoaDon getHoaDonKyTruoc(int maPhong, int thang, int nam) {
        int ky = nam * 12 + thang;
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(
                // CAST cần thiết: tham số truyền vào là chuỗi, so sánh biểu thức số với chuỗi sẽ sai
                SQL_CHON + " WHERE h." + HD_MA_PHONG + " = ? AND (h." + HD_NAM + " * 12 + h." + HD_THANG
                        + ") < CAST(? AS INTEGER)"
                        + " ORDER BY h." + HD_NAM + " DESC, h." + HD_THANG + " DESC LIMIT 1",
                new String[]{String.valueOf(maPhong), String.valueOf(ky)})) {
            return c.moveToFirst() ? docCursor(c) : null;
        }
    }

    public long insert(HoaDon h) {
        return dbHelper.getWritableDatabase().insert(TB_HOA_DON, null, taoValues(h));
    }

    public int update(HoaDon h) {
        return dbHelper.getWritableDatabase().update(TB_HOA_DON, taoValues(h),
                HD_MA_HOA_DON + " = ?", new String[]{String.valueOf(h.getMaHoaDon())});
    }

    public int delete(int maHoaDon) {
        return dbHelper.getWritableDatabase().delete(TB_HOA_DON,
                HD_MA_HOA_DON + " = ?", new String[]{String.valueOf(maHoaDon)});
    }

    /** Đánh dấu đã / chưa thanh toán; ghi lại ngày thanh toán là hôm nay. */
    public int capNhatThanhToan(int maHoaDon, boolean daThanhToan) {
        ContentValues v = new ContentValues();
        v.put(HD_DA_THANH_TOAN, daThanhToan ? 1 : 0);
        if (daThanhToan) v.put(HD_NGAY_THANH_TOAN, FormatUtils.homNayIso());
        else v.putNull(HD_NGAY_THANH_TOAN);
        return dbHelper.getWritableDatabase().update(TB_HOA_DON, v,
                HD_MA_HOA_DON + " = ?", new String[]{String.valueOf(maHoaDon)});
    }

    /** Danh sách các kỳ (tháng, năm) đã có hóa đơn, mới nhất trước. Mỗi phần tử là {thang, nam}. */
    public List<int[]> getDanhSachKy() {
        List<int[]> ds = new ArrayList<>();
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT DISTINCT " + HD_THANG + ", " + HD_NAM + " FROM " + TB_HOA_DON
                        + " ORDER BY " + HD_NAM + " DESC, " + HD_THANG + " DESC", null)) {
            while (c.moveToNext()) ds.add(new int[]{c.getInt(0), c.getInt(1)});
        }
        return ds;
    }

    /** Kỳ mới nhất có hóa đơn {thang, nam}, hoặc null nếu chưa có hóa đơn nào. */
    public int[] getKyMoiNhat() {
        List<int[]> ds = getDanhSachKy();
        return ds.isEmpty() ? null : ds.get(0);
    }

    /**
     * Thống kê một kỳ, trả về mảng:
     * {số hóa đơn, tổng phải thu, đã thu, số hóa đơn chưa thanh toán}.
     */
    public long[] thongKeKy(int thang, int nam) {
        String sql = "SELECT COUNT(*), "
                + "COALESCE(SUM(" + HD_TONG_TIEN + "), 0), "
                + "COALESCE(SUM(CASE WHEN " + HD_DA_THANH_TOAN + " = 1 THEN " + HD_TONG_TIEN + " ELSE 0 END), 0), "
                + "COALESCE(SUM(CASE WHEN " + HD_DA_THANH_TOAN + " = 0 THEN 1 ELSE 0 END), 0) "
                + "FROM " + TB_HOA_DON + " WHERE " + HD_THANG + " = ? AND " + HD_NAM + " = ?";
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(sql,
                new String[]{String.valueOf(thang), String.valueOf(nam)})) {
            if (c.moveToFirst()) {
                return new long[]{c.getLong(0), c.getLong(1), c.getLong(2), c.getLong(3)};
            }
            return new long[]{0, 0, 0, 0};
        }
    }

    private ContentValues taoValues(HoaDon h) {
        // Luôn tính lại tổng tiền trước khi ghi để dữ liệu trong CSDL không bao giờ lệch công thức
        h.capNhatTongTien();
        ContentValues v = new ContentValues();
        v.put(HD_MA_PHONG, h.getMaPhong());
        v.put(HD_THANG, h.getThang());
        v.put(HD_NAM, h.getNam());
        v.put(HD_TEN_KHACH, rongThanhNull(h.getTenKhach()));
        v.put(HD_DIEN_CU, h.getChiSoDienCu());
        v.put(HD_DIEN_MOI, h.getChiSoDienMoi());
        v.put(HD_NUOC_CU, h.getChiSoNuocCu());
        v.put(HD_NUOC_MOI, h.getChiSoNuocMoi());
        v.put(HD_DON_GIA_DIEN, h.getDonGiaDien());
        v.put(HD_DON_GIA_NUOC, h.getDonGiaNuoc());
        v.put(HD_TIEN_PHONG, h.getTienPhong());
        v.put(HD_PHI_DICH_VU, h.getPhiDichVu());
        v.put(HD_TONG_TIEN, h.getTongTien());
        v.put(HD_DA_THANH_TOAN, h.isDaThanhToan() ? 1 : 0);
        v.put(HD_NGAY_LAP, h.getNgayLap());
        v.put(HD_NGAY_THANH_TOAN, rongThanhNull(h.getNgayThanhToan()));
        v.put(HD_GHI_CHU, rongThanhNull(h.getGhiChu()));
        return v;
    }

    private HoaDon docCursor(Cursor c) {
        HoaDon h = new HoaDon();
        h.setMaHoaDon(getInt(c, HD_MA_HOA_DON));
        h.setMaPhong(getInt(c, HD_MA_PHONG));
        h.setThang(getInt(c, HD_THANG));
        h.setNam(getInt(c, HD_NAM));
        h.setTenKhach(getString(c, HD_TEN_KHACH));
        h.setChiSoDienCu(getInt(c, HD_DIEN_CU));
        h.setChiSoDienMoi(getInt(c, HD_DIEN_MOI));
        h.setChiSoNuocCu(getInt(c, HD_NUOC_CU));
        h.setChiSoNuocMoi(getInt(c, HD_NUOC_MOI));
        h.setDonGiaDien(getLong(c, HD_DON_GIA_DIEN));
        h.setDonGiaNuoc(getLong(c, HD_DON_GIA_NUOC));
        h.setTienPhong(getLong(c, HD_TIEN_PHONG));
        h.setPhiDichVu(getLong(c, HD_PHI_DICH_VU));
        h.setTongTien(getLong(c, HD_TONG_TIEN));
        h.setDaThanhToan(getInt(c, HD_DA_THANH_TOAN) == 1);
        h.setNgayLap(getString(c, HD_NGAY_LAP));
        h.setNgayThanhToan(getString(c, HD_NGAY_THANH_TOAN));
        h.setGhiChu(getString(c, HD_GHI_CHU));
        h.setTenPhong(getString(c, PT_TEN_PHONG));
        h.setTenKhu(getString(c, KT_TEN_KHU));
        h.setDiaChiKhu(getString(c, KT_DIA_CHI));
        h.setChuTro(getString(c, KT_CHU_TRO));
        h.setSdtChuTro(getString(c, KT_SDT_CHU_TRO));
        return h;
    }
}
