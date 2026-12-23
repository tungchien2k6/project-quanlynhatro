package com.nhom8.quanlynhatro;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.nhom8.quanlynhatro.model.HoaDon;
import com.nhom8.quanlynhatro.util.DocSo;
import com.nhom8.quanlynhatro.util.FormatUtils;

import org.junit.Test;

/**
 * Kiểm thử đơn vị cho phần tính tiền, đọc số thành chữ và định dạng.
 * Chạy trong Android Studio: chuột phải tệp này > Run 'TinhTienTest' (không cần máy ảo).
 */
public class TinhTienTest {

    /** Tạo hóa đơn giống hóa đơn số 6 trong dữ liệu mẫu (P101, tháng 11/2026). */
    private HoaDon hoaDonMau() {
        HoaDon h = new HoaDon();
        h.setTienPhong(2_500_000);
        h.setChiSoDienCu(1325);
        h.setChiSoDienMoi(1440);
        h.setDonGiaDien(3500);
        h.setChiSoNuocCu(219);
        h.setChiSoNuocMoi(227);
        h.setDonGiaNuoc(15000);
        h.setPhiDichVu(100_000);
        return h;
    }

    @Test
    public void tinhTienDienNuoc() {
        HoaDon h = hoaDonMau();
        assertEquals(115, h.getSoDien());
        assertEquals(402_500, h.getTienDien());
        assertEquals(8, h.getSoNuoc());
        assertEquals(120_000, h.getTienNuoc());
    }

    @Test
    public void tinhTongTien() {
        HoaDon h = hoaDonMau();
        assertEquals(3_122_500, h.tinhTongTien());
        h.capNhatTongTien();
        assertEquals(3_122_500, h.getTongTien());
    }

    @Test
    public void khongDungDienNuoc_chiTinhTienPhongVaDichVu() {
        HoaDon h = hoaDonMau();
        h.setChiSoDienMoi(h.getChiSoDienCu());
        h.setChiSoNuocMoi(h.getChiSoNuocCu());
        assertEquals(2_600_000, h.tinhTongTien());
        assertTrue(h.chiSoHopLe());
    }

    @Test
    public void chiSoMoiNhoHonCu_khongHopLe() {
        HoaDon h = hoaDonMau();
        h.setChiSoDienMoi(1000);
        assertFalse(h.chiSoHopLe());
    }

    @Test
    public void soTienLon_khongTranSo() {
        HoaDon h = new HoaDon();
        h.setChiSoDienMoi(2_000_000);
        h.setDonGiaDien(4000);
        assertEquals(8_000_000_000L, h.getTienDien());
    }

    @Test
    public void docSoThanhChu() {
        assertEquals("Không đồng", DocSo.docTien(0));
        assertEquals("Mười lăm đồng", DocSo.docTien(15));
        assertEquals("Hai mươi mốt đồng", DocSo.docTien(21));
        assertEquals("Một trăm lẻ năm đồng", DocSo.docTien(105));
        assertEquals("Một nghìn không trăm lẻ một đồng", DocSo.docTien(1001));
        assertEquals("Hai triệu không trăm lẻ năm nghìn đồng", DocSo.docTien(2_005_000));
        assertEquals("Ba triệu một trăm hai mươi hai nghìn năm trăm đồng", DocSo.docTien(3_122_500));
        assertEquals("Một tỷ đồng", DocSo.docTien(1_000_000_000));
    }

    @Test
    public void dinhDangTienVaNgay() {
        assertEquals("3.122.500 đ", FormatUtils.tien(3_122_500));
        assertEquals("0 đ", FormatUtils.tien(0));
        assertEquals("20,5", FormatUtils.soThuc(20.5));
        assertEquals("30/11/2026", FormatUtils.ngayHienThi("2026-11-30"));
        assertEquals("", FormatUtils.ngayHienThi(null));
        assertEquals("01/2027", FormatUtils.ky(1, 2027));
    }
}
