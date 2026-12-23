package com.nhom8.quanlynhatro.data;

import static com.nhom8.quanlynhatro.data.DbContract.*;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.nhom8.quanlynhatro.model.KhuTro;

import java.util.ArrayList;
import java.util.List;

/** Truy cập dữ liệu bảng KhuTro (thêm, sửa, xóa, truy vấn). */
public class KhuTroDao extends BaseDao {

    public KhuTroDao(Context context) {
        super(context);
    }

    /** Lấy tất cả khu trọ kèm số phòng và số phòng trống của từng khu. */
    public List<KhuTro> getAll() {
        List<KhuTro> ds = new ArrayList<>();
        String sql = "SELECT k.*, "
                + "(SELECT COUNT(*) FROM " + TB_PHONG_TRO + " p WHERE p." + PT_MA_KHU + " = k." + KT_MA_KHU + ") AS soPhong, "
                + "(SELECT COUNT(*) FROM " + TB_PHONG_TRO + " p WHERE p." + PT_MA_KHU + " = k." + KT_MA_KHU
                + " AND p." + PT_TRANG_THAI + " = 0) AS soPhongTrong "
                + "FROM " + TB_KHU_TRO + " k ORDER BY k." + KT_TEN_KHU;
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(sql, null)) {
            while (c.moveToNext()) {
                KhuTro k = docCursor(c);
                k.setSoPhong(getInt(c, "soPhong"));
                k.setSoPhongTrong(getInt(c, "soPhongTrong"));
                ds.add(k);
            }
        }
        return ds;
    }

    public KhuTro getById(int maKhu) {
        try (Cursor c = dbHelper.getReadableDatabase().query(TB_KHU_TRO, null,
                KT_MA_KHU + " = ?", new String[]{String.valueOf(maKhu)}, null, null, null)) {
            return c.moveToFirst() ? docCursor(c) : null;
        }
    }

    /** Kiểm tra trùng tên khu (bỏ qua chính khu đang sửa). */
    public boolean tonTaiTenKhu(String tenKhu, int boQuaMaKhu) {
        try (Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT 1 FROM " + TB_KHU_TRO + " WHERE " + KT_TEN_KHU + " = ? COLLATE NOCASE AND " + KT_MA_KHU + " <> ?",
                new String[]{tenKhu.trim(), String.valueOf(boQuaMaKhu)})) {
            return c.moveToFirst();
        }
    }

    public long insert(KhuTro k) {
        return dbHelper.getWritableDatabase().insert(TB_KHU_TRO, null, taoValues(k));
    }

    public int update(KhuTro k) {
        return dbHelper.getWritableDatabase().update(TB_KHU_TRO, taoValues(k),
                KT_MA_KHU + " = ?", new String[]{String.valueOf(k.getMaKhu())});
    }

    /** Xóa khu; các phòng và hóa đơn liên quan bị xóa theo nhờ ON DELETE CASCADE. */
    public int delete(int maKhu) {
        return dbHelper.getWritableDatabase().delete(TB_KHU_TRO,
                KT_MA_KHU + " = ?", new String[]{String.valueOf(maKhu)});
    }

    public int count() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TB_KHU_TRO, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    private ContentValues taoValues(KhuTro k) {
        ContentValues v = new ContentValues();
        v.put(KT_TEN_KHU, k.getTenKhu().trim());
        v.put(KT_DIA_CHI, k.getDiaChi().trim());
        v.put(KT_CHU_TRO, rongThanhNull(k.getChuTro()));
        v.put(KT_SDT_CHU_TRO, rongThanhNull(k.getSdtChuTro()));
        v.put(KT_GIA_DIEN, k.getGiaDien());
        v.put(KT_GIA_NUOC, k.getGiaNuoc());
        v.put(KT_PHI_DICH_VU, k.getPhiDichVu());
        v.put(KT_GHI_CHU, rongThanhNull(k.getGhiChu()));
        return v;
    }

    private KhuTro docCursor(Cursor c) {
        KhuTro k = new KhuTro();
        k.setMaKhu(getInt(c, KT_MA_KHU));
        k.setTenKhu(getString(c, KT_TEN_KHU));
        k.setDiaChi(getString(c, KT_DIA_CHI));
        k.setChuTro(getString(c, KT_CHU_TRO));
        k.setSdtChuTro(getString(c, KT_SDT_CHU_TRO));
        k.setGiaDien(getLong(c, KT_GIA_DIEN));
        k.setGiaNuoc(getLong(c, KT_GIA_NUOC));
        k.setPhiDichVu(getLong(c, KT_PHI_DICH_VU));
        k.setGhiChu(getString(c, KT_GHI_CHU));
        return k;
    }
}
