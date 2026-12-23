package com.nhom8.quanlynhatro.model;

import java.util.Locale;

/**
 * Lớp mô hình cho bảng HoaDon và là nơi DUY NHẤT chứa công thức tính tiền:
 *
 *   Tiền điện = (chỉ số điện mới - chỉ số điện cũ) x đơn giá điện
 *   Tiền nước = (chỉ số nước mới - chỉ số nước cũ) x đơn giá nước
 *   Tổng tiền = tiền phòng + tiền điện + tiền nước + phí dịch vụ
 *
 * Lớp này không phụ thuộc Android nên có thể kiểm thử bằng JUnit thông thường.
 */
public class HoaDon {

    private int maHoaDon;
    private int maPhong;
    private int thang;
    private int nam;
    private String tenKhach;      // lưu lại tên khách tại thời điểm lập hóa đơn

    private int chiSoDienCu;
    private int chiSoDienMoi;
    private int chiSoNuocCu;
    private int chiSoNuocMoi;

    // Đơn giá được "chụp" vào hóa đơn: khu trọ đổi giá sau này không làm sai hóa đơn cũ
    private long donGiaDien;
    private long donGiaNuoc;
    private long tienPhong;
    private long phiDichVu;
    private long tongTien;

    private boolean daThanhToan;
    private String ngayLap;         // yyyy-MM-dd
    private String ngayThanhToan;   // yyyy-MM-dd hoặc null
    private String ghiChu;

    // Thông tin lấy từ phép JOIN để hiển thị / xuất hóa đơn
    private String tenPhong;
    private String tenKhu;
    private String diaChiKhu;
    private String chuTro;
    private String sdtChuTro;

    // ===================== Tính toán =====================

    public int getSoDien() {
        return chiSoDienMoi - chiSoDienCu;
    }

    public int getSoNuoc() {
        return chiSoNuocMoi - chiSoNuocCu;
    }

    public long getTienDien() {
        return (long) getSoDien() * donGiaDien;
    }

    public long getTienNuoc() {
        return (long) getSoNuoc() * donGiaNuoc;
    }

    public long tinhTongTien() {
        return tienPhong + getTienDien() + getTienNuoc() + phiDichVu;
    }

    /** Tính lại và gán vào thuộc tính tongTien (gọi trước khi lưu). */
    public void capNhatTongTien() {
        tongTien = tinhTongTien();
    }

    /** Kiểm tra chỉ số mới không nhỏ hơn chỉ số cũ. */
    public boolean chiSoHopLe() {
        return getSoDien() >= 0 && getSoNuoc() >= 0;
    }

    /** Chuỗi kỳ hóa đơn dạng "11/2026". */
    public String getKy() {
        return String.format(Locale.US, "%02d/%d", thang, nam);
    }

    // ===================== Getter / Setter =====================

    public int getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(int maHoaDon) { this.maHoaDon = maHoaDon; }

    public int getMaPhong() { return maPhong; }
    public void setMaPhong(int maPhong) { this.maPhong = maPhong; }

    public int getThang() { return thang; }
    public void setThang(int thang) { this.thang = thang; }

    public int getNam() { return nam; }
    public void setNam(int nam) { this.nam = nam; }

    public String getTenKhach() { return tenKhach; }
    public void setTenKhach(String tenKhach) { this.tenKhach = tenKhach; }

    public int getChiSoDienCu() { return chiSoDienCu; }
    public void setChiSoDienCu(int chiSoDienCu) { this.chiSoDienCu = chiSoDienCu; }

    public int getChiSoDienMoi() { return chiSoDienMoi; }
    public void setChiSoDienMoi(int chiSoDienMoi) { this.chiSoDienMoi = chiSoDienMoi; }

    public int getChiSoNuocCu() { return chiSoNuocCu; }
    public void setChiSoNuocCu(int chiSoNuocCu) { this.chiSoNuocCu = chiSoNuocCu; }

    public int getChiSoNuocMoi() { return chiSoNuocMoi; }
    public void setChiSoNuocMoi(int chiSoNuocMoi) { this.chiSoNuocMoi = chiSoNuocMoi; }

    public long getDonGiaDien() { return donGiaDien; }
    public void setDonGiaDien(long donGiaDien) { this.donGiaDien = donGiaDien; }

    public long getDonGiaNuoc() { return donGiaNuoc; }
    public void setDonGiaNuoc(long donGiaNuoc) { this.donGiaNuoc = donGiaNuoc; }

    public long getTienPhong() { return tienPhong; }
    public void setTienPhong(long tienPhong) { this.tienPhong = tienPhong; }

    public long getPhiDichVu() { return phiDichVu; }
    public void setPhiDichVu(long phiDichVu) { this.phiDichVu = phiDichVu; }

    public long getTongTien() { return tongTien; }
    public void setTongTien(long tongTien) { this.tongTien = tongTien; }

    public boolean isDaThanhToan() { return daThanhToan; }
    public void setDaThanhToan(boolean daThanhToan) { this.daThanhToan = daThanhToan; }

    public String getNgayLap() { return ngayLap; }
    public void setNgayLap(String ngayLap) { this.ngayLap = ngayLap; }

    public String getNgayThanhToan() { return ngayThanhToan; }
    public void setNgayThanhToan(String ngayThanhToan) { this.ngayThanhToan = ngayThanhToan; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }

    public String getTenKhu() { return tenKhu; }
    public void setTenKhu(String tenKhu) { this.tenKhu = tenKhu; }

    public String getDiaChiKhu() { return diaChiKhu; }
    public void setDiaChiKhu(String diaChiKhu) { this.diaChiKhu = diaChiKhu; }

    public String getChuTro() { return chuTro; }
    public void setChuTro(String chuTro) { this.chuTro = chuTro; }

    public String getSdtChuTro() { return sdtChuTro; }
    public void setSdtChuTro(String sdtChuTro) { this.sdtChuTro = sdtChuTro; }
}
