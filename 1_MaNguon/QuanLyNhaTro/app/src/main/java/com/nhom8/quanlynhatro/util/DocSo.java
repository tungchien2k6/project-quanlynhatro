package com.nhom8.quanlynhatro.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Đọc số tiền thành chữ tiếng Việt để in trên hóa đơn.
 * Ví dụ: 3122500 -> "Ba triệu một trăm hai mươi hai nghìn năm trăm đồng".
 * Không phụ thuộc Android nên kiểm thử được bằng JUnit.
 */
public final class DocSo {

    private static final String[] CHU_SO = {
            "không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"
    };
    private static final String[] DON_VI = {"", "nghìn", "triệu", "tỷ", "nghìn tỷ"};
    private static final long GIOI_HAN = 1_000_000_000_000_000L; // 10^15

    private DocSo() {
    }

    public static String docTien(long soTien) {
        if (soTien == 0) return "Không đồng";
        if (Math.abs(soTien) >= GIOI_HAN) return FormatUtils.so(soTien) + " đồng";

        String dau = soTien < 0 ? "âm " : "";
        long so = Math.abs(soTien);

        // Tách thành từng nhóm 3 chữ số, nhóm hàng đơn vị ở đầu danh sách
        List<Integer> nhom = new ArrayList<>();
        while (so > 0) {
            nhom.add((int) (so % 1000));
            so /= 1000;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = nhom.size() - 1; i >= 0; i--) {
            int n = nhom.get(i);
            if (n == 0) continue;
            boolean laNhomDauTien = (i == nhom.size() - 1);
            sb.append(docBaChuSo(n, !laNhomDauTien)).append(' ').append(DON_VI[i]).append(' ');
        }

        String ketQua = (dau + sb).trim().replaceAll("\\s+", " ");
        return Character.toUpperCase(ketQua.charAt(0)) + ketQua.substring(1) + " đồng";
    }

    /**
     * Đọc một nhóm 3 chữ số.
     * @param docDayDu true nếu không phải nhóm đầu tiên: phải đọc cả "không trăm", "lẻ".
     */
    static String docBaChuSo(int n, boolean docDayDu) {
        int tram = n / 100;
        int chuc = (n / 10) % 10;
        int donVi = n % 10;
        StringBuilder sb = new StringBuilder();

        if (tram > 0 || docDayDu) {
            sb.append(CHU_SO[tram]).append(" trăm ");
        }

        if (chuc == 0) {
            if (donVi != 0 && (tram > 0 || docDayDu)) sb.append("lẻ ");
        } else if (chuc == 1) {
            sb.append("mười ");
        } else {
            sb.append(CHU_SO[chuc]).append(" mươi ");
        }

        if (donVi != 0) {
            if (donVi == 1 && chuc > 1) sb.append("mốt");
            else if (donVi == 5 && chuc > 0) sb.append("lăm");
            else sb.append(CHU_SO[donVi]);
        }
        return sb.toString().trim();
    }
}
