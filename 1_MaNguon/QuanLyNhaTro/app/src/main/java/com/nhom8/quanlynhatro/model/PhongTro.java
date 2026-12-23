package com.nhom8.quanlynhatro.model;

/**
 * Lớp mô hình cho bảng PhongTro.
 * Theo yêu cầu đề bài CSDL chỉ có 3 bảng, nên thông tin khách thuê hiện tại
 * được lưu ngay trong bảng PhongTro (mỗi phòng tại một thời điểm có một hợp đồng).
 */
public class PhongTro {

    public static final int TRANG_THAI_TRONG = 0;
    public static final int TRANG_THAI_DA_THUE = 1;

    private int maPhong;
    private int maKhu;
    private String tenPhong;
    private double dienTich;      // m2
    private long giaThue;         // đồng / tháng
    private int soNguoiToiDa;
    private int trangThai = TRANG_THAI_TRONG;

    // Thông tin khách thuê hiện tại
    private String tenKhach;
    private String sdtKhach;
    private String cccdKhach;
    private String ngayVao;       // định dạng yyyy-MM-dd
    private int soNguoiO;

    // Lấy từ phép JOIN với bảng KhuTro để hiển thị
    private String tenKhu;

    public boolean isDaThue() {
        return trangThai == TRANG_THAI_DA_THUE;
    }

    /** Trả phòng: xóa thông tin khách hiện tại, phòng trở về trạng thái trống. */
    public void traPhong() {
        trangThai = TRANG_THAI_TRONG;
        tenKhach = null;
        sdtKhach = null;
        cccdKhach = null;
        ngayVao = null;
        soNguoiO = 0;
    }

    public int getMaPhong() { return maPhong; }
    public void setMaPhong(int maPhong) { this.maPhong = maPhong; }

    public int getMaKhu() { return maKhu; }
    public void setMaKhu(int maKhu) { this.maKhu = maKhu; }

    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }

    public double getDienTich() { return dienTich; }
    public void setDienTich(double dienTich) { this.dienTich = dienTich; }

    public long getGiaThue() { return giaThue; }
    public void setGiaThue(long giaThue) { this.giaThue = giaThue; }

    public int getSoNguoiToiDa() { return soNguoiToiDa; }
    public void setSoNguoiToiDa(int soNguoiToiDa) { this.soNguoiToiDa = soNguoiToiDa; }

    public int getTrangThai() { return trangThai; }
    public void setTrangThai(int trangThai) { this.trangThai = trangThai; }

    public String getTenKhach() { return tenKhach; }
    public void setTenKhach(String tenKhach) { this.tenKhach = tenKhach; }

    public String getSdtKhach() { return sdtKhach; }
    public void setSdtKhach(String sdtKhach) { this.sdtKhach = sdtKhach; }

    public String getCccdKhach() { return cccdKhach; }
    public void setCccdKhach(String cccdKhach) { this.cccdKhach = cccdKhach; }

    public String getNgayVao() { return ngayVao; }
    public void setNgayVao(String ngayVao) { this.ngayVao = ngayVao; }

    public int getSoNguoiO() { return soNguoiO; }
    public void setSoNguoiO(int soNguoiO) { this.soNguoiO = soNguoiO; }

    public String getTenKhu() { return tenKhu; }
    public void setTenKhu(String tenKhu) { this.tenKhu = tenKhu; }

    /** Dùng cho Spinner chọn phòng ở màn hình lập hóa đơn. */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(tenPhong);
        if (tenKhu != null) sb.append(" - ").append(tenKhu);
        if (isDaThue() && tenKhach != null) sb.append(" (").append(tenKhach).append(")");
        return sb.toString();
    }
}
