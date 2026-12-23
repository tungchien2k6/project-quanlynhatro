package com.nhom8.quanlynhatro.data;

import android.content.Context;
import android.database.Cursor;

/**
 * Lớp cha của các DAO: giữ tham chiếu DatabaseHelper và các hàm đọc Cursor theo tên cột.
 */
abstract class BaseDao {

    protected final DatabaseHelper dbHelper;

    protected BaseDao(Context context) {
        this.dbHelper = DatabaseHelper.getInstance(context);
    }

    protected static String getString(Cursor c, String cot) {
        int i = c.getColumnIndex(cot);
        return (i < 0 || c.isNull(i)) ? null : c.getString(i);
    }

    protected static int getInt(Cursor c, String cot) {
        int i = c.getColumnIndex(cot);
        return (i < 0 || c.isNull(i)) ? 0 : c.getInt(i);
    }

    protected static long getLong(Cursor c, String cot) {
        int i = c.getColumnIndex(cot);
        return (i < 0 || c.isNull(i)) ? 0L : c.getLong(i);
    }

    protected static double getDouble(Cursor c, String cot) {
        int i = c.getColumnIndex(cot);
        return (i < 0 || c.isNull(i)) ? 0d : c.getDouble(i);
    }

    /** Chuỗi rỗng được lưu thành NULL để dữ liệu thống nhất. */
    protected static String rongThanhNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}
