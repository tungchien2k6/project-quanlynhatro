package com.nhom8.quanlynhatro.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Các hàm định dạng tiền, số và ngày theo kiểu Việt Nam. Không phụ thuộc Android. */
public final class FormatUtils {

    private static final DecimalFormat DINH_DANG_SO;
    private static final DecimalFormat DINH_DANG_SO_THUC;
    private static final DateTimeFormatter NGAY_VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    static {
        DecimalFormatSymbols kyHieu = new DecimalFormatSymbols(Locale.US);
        kyHieu.setGroupingSeparator('.');
        kyHieu.setDecimalSeparator(',');
        DINH_DANG_SO = new DecimalFormat("#,##0", kyHieu);
        DINH_DANG_SO_THUC = new DecimalFormat("#,##0.##", kyHieu);
    }

    private FormatUtils() {
    }

    /** 2500000 -> "2.500.000 đ" */
    public static String tien(long soTien) {
        return DINH_DANG_SO.format(soTien) + " đ";
    }

    /** 2500000 -> "2.500.000" */
    public static String so(long so) {
        return DINH_DANG_SO.format(so);
    }

    /** 20.5 -> "20,5" */
    public static String soThuc(double so) {
        return DINH_DANG_SO_THUC.format(so);
    }

    /** "11/2026" */
    public static String ky(int thang, int nam) {
        return String.format(Locale.US, "%02d/%d", thang, nam);
    }

    /** Ngày hôm nay dạng ISO "yyyy-MM-dd" (dạng lưu trong CSDL, sắp xếp được). */
    public static String homNayIso() {
        return LocalDate.now().toString();
    }

    /** "2026-11-30" -> "30/11/2026". Trả về chuỗi rỗng nếu null, giữ nguyên nếu sai định dạng. */
    public static String ngayHienThi(String iso) {
        if (iso == null || iso.isEmpty()) return "";
        try {
            return LocalDate.parse(iso).format(NGAY_VN);
        } catch (DateTimeParseException e) {
            return iso;
        }
    }

    /** Tạo chuỗi ISO từ ngày/tháng/năm (tháng tính từ 1). */
    public static String ngayIso(int nam, int thang, int ngay) {
        return LocalDate.of(nam, thang, ngay).toString();
    }

    /** Đọc chuỗi ISO thành LocalDate, trả về hôm nay nếu không đọc được. */
    public static LocalDate docNgay(String iso) {
        try {
            return iso == null ? LocalDate.now() : LocalDate.parse(iso);
        } catch (DateTimeParseException e) {
            return LocalDate.now();
        }
    }

    /** Chuỗi null thành chuỗi rỗng để hiển thị an toàn. */
    public static String khongNull(String s) {
        return s == null ? "" : s;
    }
}
