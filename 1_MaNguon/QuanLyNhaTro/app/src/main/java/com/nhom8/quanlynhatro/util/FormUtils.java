package com.nhom8.quanlynhatro.util;

import android.widget.EditText;

/** Hàm tiện ích đọc / ghi giá trị của ô nhập (EditText). */
public final class FormUtils {

    private FormUtils() {
    }

    public static String text(EditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    public static boolean rong(EditText e) {
        return text(e).isEmpty();
    }

    public static long docLong(EditText e, long macDinh) {
        try {
            return Long.parseLong(text(e));
        } catch (NumberFormatException ex) {
            return macDinh;
        }
    }

    public static int docInt(EditText e, int macDinh) {
        try {
            return Integer.parseInt(text(e));
        } catch (NumberFormatException ex) {
            return macDinh;
        }
    }

    /** Chấp nhận cả dấu phẩy và dấu chấm thập phân (20,5 hoặc 20.5). */
    public static double docDouble(EditText e, double macDinh) {
        try {
            return Double.parseDouble(text(e).replace(',', '.'));
        } catch (NumberFormatException ex) {
            return macDinh;
        }
    }

    public static void ghiSo(EditText e, long giaTri) {
        e.setText(String.valueOf(giaTri));
    }

    /** Ghi số thực, bỏ phần ".0" nếu là số nguyên (20.0 -> "20"). */
    public static void ghiSoThuc(EditText e, double giaTri) {
        if (giaTri == Math.floor(giaTri)) e.setText(String.valueOf((long) giaTri));
        else e.setText(String.valueOf(giaTri));
    }

    /** Báo lỗi trên ô nhập và đưa con trỏ về ô đó. Luôn trả về false để viết gọn khi kiểm tra. */
    public static boolean baoLoi(EditText e, String thongBao) {
        e.setError(thongBao);
        e.requestFocus();
        return false;
    }
}
