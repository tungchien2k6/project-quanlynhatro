package com.nhom8.quanlynhatro.model;

/**
 * Lớp mô hình cho bảng KhuTro.
 * Đơn giá điện, nước và phí dịch vụ đặt ở cấp khu vì thực tế mỗi khu trọ
 * thường áp dụng chung một mức giá cho tất cả các phòng.
 */
public class KhuTro {

    private int maKhu;
    private String tenKhu;
    private String diaChi;
    private String chuTro;
    private String sdtChuTro;
    private long giaDien;     // đồng / kWh
    private long giaNuoc;     // đồng / m3
    private long phiDichVu;   // đồng / phòng / tháng (rác, wifi...)
    private String ghiChu;

    // Hai thuộc tính thống kê: không lưu trong bảng, được tính khi truy vấn
    private int soPhong;
    private int soPhongTrong;

    public KhuTro() {
    }

    public KhuTro(int maKhu, String tenKhu) {
        this.maKhu = maKhu;
        this.tenKhu = tenKhu;
    }

    public int getMaKhu() { return maKhu; }
    public void setMaKhu(int maKhu) { this.maKhu = maKhu; }

    public String getTenKhu() { return tenKhu; }
    public void setTenKhu(String tenKhu) { this.tenKhu = tenKhu; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public String getChuTro() { return chuTro; }
    public void setChuTro(String chuTro) { this.chuTro = chuTro; }

    public String getSdtChuTro() { return sdtChuTro; }
    public void setSdtChuTro(String sdtChuTro) { this.sdtChuTro = sdtChuTro; }

    public long getGiaDien() { return giaDien; }
    public void setGiaDien(long giaDien) { this.giaDien = giaDien; }

    public long getGiaNuoc() { return giaNuoc; }
    public void setGiaNuoc(long giaNuoc) { this.giaNuoc = giaNuoc; }

    public long getPhiDichVu() { return phiDichVu; }
    public void setPhiDichVu(long phiDichVu) { this.phiDichVu = phiDichVu; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public int getSoPhong() { return soPhong; }
    public void setSoPhong(int soPhong) { this.soPhong = soPhong; }

    public int getSoPhongTrong() { return soPhongTrong; }
    public void setSoPhongTrong(int soPhongTrong) { this.soPhongTrong = soPhongTrong; }

    /** Spinner dùng toString() để hiển thị, nên trả về tên khu. */
    @Override
    public String toString() {
        return tenKhu;
    }
}
