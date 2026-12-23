package com.nhom8.quanlynhatro.util;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;

import com.nhom8.quanlynhatro.model.HoaDon;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Locale;

/**
 * Xuất hóa đơn ra hai dạng:
 *  - Văn bản thuần (để chia sẻ qua Zalo, Messenger, SMS...)
 *  - Tệp PDF khổ A5, vẽ bằng lớp PdfDocument có sẵn của Android (không cần thư viện ngoài).
 */
public final class InvoiceExporter {

    // Khổ A5 tính bằng point (1/72 inch)
    private static final int RONG = 420;
    private static final int CAO = 595;
    private static final int LE = 32;

    private InvoiceExporter() {
    }

    // ============================ Mô tả dùng chung ============================

    /** "1.325 → 1.440 (115 kWh × 3.500 đ)" */
    public static String moTaDien(HoaDon h) {
        return FormatUtils.so(h.getChiSoDienCu()) + " → " + FormatUtils.so(h.getChiSoDienMoi())
                + " (" + FormatUtils.so(h.getSoDien()) + " kWh × " + FormatUtils.tien(h.getDonGiaDien()) + ")";
    }

    /** "219 → 227 (8 m³ × 15.000 đ)" */
    public static String moTaNuoc(HoaDon h) {
        return FormatUtils.so(h.getChiSoNuocCu()) + " → " + FormatUtils.so(h.getChiSoNuocMoi())
                + " (" + FormatUtils.so(h.getSoNuoc()) + " m³ × " + FormatUtils.tien(h.getDonGiaNuoc()) + ")";
    }

    public static String moTaTrangThai(HoaDon h) {
        if (!h.isDaThanhToan()) return "Chưa thanh toán";
        String ngay = FormatUtils.ngayHienThi(h.getNgayThanhToan());
        return ngay.isEmpty() ? "Đã thanh toán" : "Đã thanh toán ngày " + ngay;
    }

    public static String tenTepPdf(HoaDon h) {
        return String.format(Locale.US, "HoaDon_%s_%02d-%d.pdf",
                h.getTenPhong().replaceAll("[^A-Za-z0-9]", ""), h.getThang(), h.getNam());
    }

    // ============================ Văn bản ============================

    public static String taoVanBan(HoaDon h) {
        String ke = "------------------------------\n";
        StringBuilder sb = new StringBuilder();
        sb.append("HÓA ĐƠN TIỀN PHÒNG - THÁNG ").append(h.getKy()).append('\n');
        sb.append(h.getTenKhu()).append('\n');
        if (h.getDiaChiKhu() != null) sb.append(h.getDiaChiKhu()).append('\n');
        sb.append(ke);
        sb.append("Phòng: ").append(h.getTenPhong()).append('\n');
        if (h.getTenKhach() != null) sb.append("Khách thuê: ").append(h.getTenKhach()).append('\n');
        sb.append("Ngày lập: ").append(FormatUtils.ngayHienThi(h.getNgayLap())).append('\n');
        sb.append(ke);
        sb.append("Tiền phòng: ").append(FormatUtils.tien(h.getTienPhong())).append('\n');
        sb.append("Tiền điện: ").append(moTaDien(h)).append(" = ").append(FormatUtils.tien(h.getTienDien())).append('\n');
        sb.append("Tiền nước: ").append(moTaNuoc(h)).append(" = ").append(FormatUtils.tien(h.getTienNuoc())).append('\n');
        sb.append("Phí dịch vụ: ").append(FormatUtils.tien(h.getPhiDichVu())).append('\n');
        sb.append(ke);
        sb.append("TỔNG CỘNG: ").append(FormatUtils.tien(h.getTongTien())).append('\n');
        sb.append("(").append(DocSo.docTien(h.getTongTien())).append(")\n");
        sb.append("Trạng thái: ").append(moTaTrangThai(h)).append('\n');
        if (h.getGhiChu() != null) sb.append("Ghi chú: ").append(h.getGhiChu()).append('\n');
        if (h.getChuTro() != null) {
            sb.append("Liên hệ chủ trọ: ").append(h.getChuTro());
            if (h.getSdtChuTro() != null) sb.append(" - ").append(h.getSdtChuTro());
            sb.append('\n');
        }
        return sb.toString();
    }

    // ============================ PDF ============================

    public static void xuatPdf(HoaDon h, OutputStream out) throws IOException {
        PdfDocument doc = new PdfDocument();
        try {
            PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(RONG, CAO, 1).create();
            PdfDocument.Page trang = doc.startPage(info);
            veHoaDon(trang.getCanvas(), h);
            doc.finishPage(trang);
            doc.writeTo(out);
        } finally {
            doc.close();
        }
    }

    private static void veHoaDon(Canvas cv, HoaDon h) {
        Typeface dam = Typeface.create(Typeface.DEFAULT, Typeface.BOLD);

        Paint thuong = taoBut(10.5f, 0xFF080F1B, null, Paint.Align.LEFT);
        Paint phu = taoBut(9.5f, 0xFF5A6B7D, null, Paint.Align.LEFT);
        Paint phuGiua = taoBut(9.5f, 0xFF5A6B7D, null, Paint.Align.CENTER);
        Paint damTrai = taoBut(10.5f, 0xFF080F1B, dam, Paint.Align.LEFT);
        Paint thuongPhai = taoBut(10.5f, 0xFF080F1B, null, Paint.Align.RIGHT);
        Paint tieuDeKhu = taoBut(12f, 0xFF329DD2, dam, Paint.Align.CENTER);
        Paint tieuDe = taoBut(18f, 0xFF080F1B, dam, Paint.Align.CENTER);
        Paint tongTien = taoBut(13f, 0xFFEB2F33, dam, Paint.Align.RIGHT);
        Paint tongNhan = taoBut(12f, 0xFF080F1B, dam, Paint.Align.LEFT);
        Paint ke = new Paint();
        ke.setColor(0xFFB5C3D1);
        ke.setStrokeWidth(0.8f);

        float giua = RONG / 2f;
        float phai = RONG - LE;
        float cotChiTiet = LE + 88;
        float y = 48;

        // Tiêu đề khu trọ
        cv.drawText(h.getTenKhu().toUpperCase(Locale.forLanguageTag("vi")), giua, y, tieuDeKhu);
        y += 14;
        if (h.getDiaChiKhu() != null) {
            cv.drawText(h.getDiaChiKhu(), giua, y, phuGiua);
            y += 12;
        }
        if (h.getChuTro() != null) {
            String lienHe = "Chủ trọ: " + h.getChuTro()
                    + (h.getSdtChuTro() != null ? " - ĐT: " + h.getSdtChuTro() : "");
            cv.drawText(lienHe, giua, y, phuGiua);
        }
        y += 34;

        cv.drawText("HÓA ĐƠN TIỀN PHÒNG", giua, y, tieuDe);
        y += 16;
        cv.drawText("Tháng " + h.getKy(), giua, y, phuGiua);
        y += 28;

        // Thông tin chung
        y = veDongThongTin(cv, "Mã hóa đơn:", String.format(Locale.US, "HD%05d", h.getMaHoaDon()), y, phu, thuong);
        y = veDongThongTin(cv, "Phòng:", h.getTenPhong(), y, phu, damTrai);
        y = veDongThongTin(cv, "Khách thuê:", FormatUtils.khongNull(h.getTenKhach()), y, phu, thuong);
        y = veDongThongTin(cv, "Ngày lập:", FormatUtils.ngayHienThi(h.getNgayLap()), y, phu, thuong);
        y += 6;

        // Bảng chi tiết
        cv.drawLine(LE, y, phai, y, ke);
        y += 15;
        cv.drawText("Khoản mục", LE, y, phu);
        cv.drawText("Chi tiết", cotChiTiet, y, phu);
        Paint phuPhai = taoBut(9.5f, 0xFF5A6B7D, null, Paint.Align.RIGHT);
        cv.drawText("Thành tiền", phai, y, phuPhai);
        y += 8;
        cv.drawLine(LE, y, phai, y, ke);
        y += 18;

        y = veDongChiTiet(cv, "Tiền phòng", "", h.getTienPhong(), y, thuong, phu, thuongPhai, cotChiTiet, phai);
        y = veDongChiTiet(cv, "Tiền điện", moTaDien(h), h.getTienDien(), y, thuong, phu, thuongPhai, cotChiTiet, phai);
        y = veDongChiTiet(cv, "Tiền nước", moTaNuoc(h), h.getTienNuoc(), y, thuong, phu, thuongPhai, cotChiTiet, phai);
        y = veDongChiTiet(cv, "Phí dịch vụ", "Rác, wifi, vệ sinh chung", h.getPhiDichVu(), y, thuong, phu, thuongPhai, cotChiTiet, phai);

        y -= 6;
        cv.drawLine(LE, y, phai, y, ke);
        y += 20;
        cv.drawText("TỔNG CỘNG", LE, y, tongNhan);
        cv.drawText(FormatUtils.tien(h.getTongTien()), phai, y, tongTien);
        y += 16;
        veVuaKhung(cv, "Bằng chữ: " + DocSo.docTien(h.getTongTien()), LE, y, phu, phai - LE);
        y += 18;
        cv.drawText("Trạng thái: " + moTaTrangThai(h), LE, y, h.isDaThanhToan() ? damTrai : thuong);
        y += 16;
        if (h.getGhiChu() != null) {
            veVuaKhung(cv, "Ghi chú: " + h.getGhiChu(), LE, y, phu, phai - LE);
            y += 16;
        }

        // Chữ ký
        y += 24;
        float cotTrai = LE + 70;
        float cotPhai = RONG - LE - 70;
        Paint damGiua = taoBut(10.5f, 0xFF080F1B, dam, Paint.Align.CENTER);
        cv.drawText("Người thuê", cotTrai, y, damGiua);
        cv.drawText("Chủ trọ", cotPhai, y, damGiua);
        y += 12;
        cv.drawText("(Ký, ghi rõ họ tên)", cotTrai, y, phuGiua);
        cv.drawText("(Ký, ghi rõ họ tên)", cotPhai, y, phuGiua);
        if (h.getChuTro() != null) {
            cv.drawText(h.getChuTro(), cotPhai, y + 56, taoBut(10.5f, 0xFF080F1B, null, Paint.Align.CENTER));
        }
        if (h.getTenKhach() != null) {
            cv.drawText(h.getTenKhach(), cotTrai, y + 56, taoBut(10.5f, 0xFF080F1B, null, Paint.Align.CENTER));
        }

        // Chân trang
        Paint chan = taoBut(8f, 0xFF8496AA, null, Paint.Align.CENTER);
        cv.drawText("Xuất từ ứng dụng Quản lý nhà trọ - ngày " + FormatUtils.ngayHienThi(FormatUtils.homNayIso()),
                giua, CAO - 24, chan);
    }

    private static float veDongThongTin(Canvas cv, String nhan, String giaTri, float y, Paint butNhan, Paint butGiaTri) {
        cv.drawText(nhan, LE, y, butNhan);
        cv.drawText(giaTri, LE + 88, y, butGiaTri);
        return y + 16;
    }

    private static float veDongChiTiet(Canvas cv, String khoan, String chiTiet, long thanhTien, float y,
                                       Paint butKhoan, Paint butChiTiet, Paint butTien, float cotChiTiet, float phai) {
        cv.drawText(khoan, LE, y, butKhoan);
        // Chừa khoảng 70pt bên phải cho cột thành tiền
        if (!chiTiet.isEmpty()) veVuaKhung(cv, chiTiet, cotChiTiet, y, butChiTiet, phai - 70 - cotChiTiet);
        cv.drawText(FormatUtils.tien(thanhTien), phai, y, butTien);
        return y + 22;
    }

    /** Vẽ chữ; nếu dài quá bề rộng cho phép thì thu nhỏ cỡ chữ cho vừa. */
    private static void veVuaKhung(Canvas cv, String chu, float x, float y, Paint but, float rongToiDa) {
        float rong = but.measureText(chu);
        if (rong <= rongToiDa) {
            cv.drawText(chu, x, y, but);
            return;
        }
        Paint nho = new Paint(but);
        nho.setTextSize(but.getTextSize() * rongToiDa / rong);
        cv.drawText(chu, x, y, nho);
    }

    private static Paint taoBut(float coChu, int mau, Typeface kieu, Paint.Align canLe) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTextSize(coChu);
        p.setColor(mau);
        p.setTextAlign(canLe);
        if (kieu != null) p.setTypeface(kieu);
        return p;
    }
}
