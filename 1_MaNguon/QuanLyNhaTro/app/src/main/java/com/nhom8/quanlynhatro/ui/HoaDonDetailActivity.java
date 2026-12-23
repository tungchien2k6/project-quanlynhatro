package com.nhom8.quanlynhatro.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.nhom8.quanlynhatro.R;
import com.nhom8.quanlynhatro.data.HoaDonDao;
import com.nhom8.quanlynhatro.model.HoaDon;
import com.nhom8.quanlynhatro.util.DocSo;
import com.nhom8.quanlynhatro.util.FormatUtils;
import com.nhom8.quanlynhatro.util.InvoiceExporter;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Locale;

/** Xem chi tiết hóa đơn; xác nhận thanh toán; xuất PDF; chia sẻ; sửa; xóa. */
public class HoaDonDetailActivity extends BaseActivity {

    public static final String EXTRA_MA_HOA_DON = "maHoaDon";

    private HoaDonDao hoaDonDao;
    private int maHoaDon;
    private HoaDon hoaDon;

    private TextView tvKy, tvTongTien, tvTrangThai, tvGhiChu;
    private LinearLayout layoutThongTin, layoutChiTiet;
    private Button btnThanhToan;

    /** Mở hộp thoại hệ thống để người dùng chọn nơi lưu tệp PDF (không cần xin quyền bộ nhớ). */
    private final ActivityResultLauncher<String> chonNoiLuuPdf = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/pdf"), this::ghiPdf);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hoa_don_detail);
        caiDatThanhTieuDe(getString(R.string.tieu_de_chi_tiet_hoa_don));

        hoaDonDao = new HoaDonDao(this);
        maHoaDon = getIntent().getIntExtra(EXTRA_MA_HOA_DON, 0);

        tvKy = findViewById(R.id.tvKy);
        tvTongTien = findViewById(R.id.tvTongTien);
        tvTrangThai = findViewById(R.id.tvTrangThai);
        tvGhiChu = findViewById(R.id.tvGhiChu);
        layoutThongTin = findViewById(R.id.layoutThongTin);
        layoutChiTiet = findViewById(R.id.layoutChiTiet);
        btnThanhToan = findViewById(R.id.btnThanhToan);

        btnThanhToan.setOnClickListener(v -> doiTrangThaiThanhToan());
        findViewById(R.id.btnXuatPdf).setOnClickListener(v ->
                chonNoiLuuPdf.launch(InvoiceExporter.tenTepPdf(hoaDon)));
        findViewById(R.id.btnChiaSe).setOnClickListener(v -> chiaSe());
        findViewById(R.id.btnSua).setOnClickListener(v -> {
            Intent i = new Intent(this, HoaDonFormActivity.class);
            i.putExtra(HoaDonFormActivity.EXTRA_MA_HOA_DON, maHoaDon);
            startActivity(i);
        });
        findViewById(R.id.btnXoa).setOnClickListener(v -> xacNhanXoa());
    }

    /** Tải lại mỗi khi quay về (ví dụ sau khi sửa hóa đơn). */
    @Override
    protected void onResume() {
        super.onResume();
        taiHoaDon();
    }

    private void taiHoaDon() {
        hoaDon = hoaDonDao.getById(maHoaDon);
        if (hoaDon == null) {
            thongBao("Không tìm thấy hóa đơn");
            finish();
            return;
        }
        hienThi(hoaDon);
    }

    private void hienThi(HoaDon h) {
        tvKy.setText("Tháng " + h.getKy());

        layoutThongTin.removeAllViews();
        themDong(layoutThongTin, "Mã hóa đơn", String.format(Locale.US, "HD%05d", h.getMaHoaDon()), false);
        themDong(layoutThongTin, "Khu trọ", h.getTenKhu(), false);
        themDong(layoutThongTin, "Phòng", h.getTenPhong(), true);
        themDong(layoutThongTin, "Khách thuê", FormatUtils.khongNull(h.getTenKhach()), false);
        themDong(layoutThongTin, "Ngày lập", FormatUtils.ngayHienThi(h.getNgayLap()), false);

        layoutChiTiet.removeAllViews();
        themDong(layoutChiTiet, "Tiền phòng", FormatUtils.tien(h.getTienPhong()), false);
        themDong(layoutChiTiet, "Tiền điện\n" + InvoiceExporter.moTaDien(h), FormatUtils.tien(h.getTienDien()), false);
        themDong(layoutChiTiet, "Tiền nước\n" + InvoiceExporter.moTaNuoc(h), FormatUtils.tien(h.getTienNuoc()), false);
        themDong(layoutChiTiet, "Phí dịch vụ", FormatUtils.tien(h.getPhiDichVu()), false);

        tvTongTien.setText(FormatUtils.tien(h.getTongTien()));
        tvTrangThai.setText(InvoiceExporter.moTaTrangThai(h));
        tvTrangThai.setTextColor(ContextCompat.getColor(this,
                h.isDaThanhToan() ? R.color.trang_thai_xanh : R.color.trang_thai_do));

        String ghiChu = "Bằng chữ: " + DocSo.docTien(h.getTongTien());
        if (h.getGhiChu() != null) ghiChu += "\nGhi chú: " + h.getGhiChu();
        tvGhiChu.setText(ghiChu);
        tvGhiChu.setVisibility(View.VISIBLE);

        btnThanhToan.setText(h.isDaThanhToan() ? "Hủy xác nhận thanh toán" : "Xác nhận đã thanh toán");
    }

    /** Thêm một dòng "nhãn ... giá trị" (layout row_hoa_don.xml) vào khung chứa. */
    private void themDong(LinearLayout khung, String nhan, String giaTri, boolean inDam) {
        View dong = getLayoutInflater().inflate(R.layout.row_hoa_don, khung, false);
        TextView tvNhan = dong.findViewById(R.id.tvNhan);
        TextView tvGiaTri = dong.findViewById(R.id.tvGiaTri);
        tvNhan.setText(nhan);
        tvGiaTri.setText(giaTri);
        if (inDam) tvGiaTri.setTypeface(null, Typeface.BOLD);
        khung.addView(dong);
    }

    private void doiTrangThaiThanhToan() {
        boolean daThanhToan = !hoaDon.isDaThanhToan();
        hoaDonDao.capNhatThanhToan(maHoaDon, daThanhToan);
        thongBao(daThanhToan ? "Đã xác nhận thanh toán" : "Đã chuyển về chưa thanh toán");
        taiHoaDon();
    }

    private void ghiPdf(Uri uri) {
        if (uri == null || hoaDon == null) return; // người dùng bấm hủy
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out == null) throw new IOException("Không mở được tệp để ghi");
            InvoiceExporter.xuatPdf(hoaDon, out);
        } catch (IOException e) {
            thongBao("Xuất PDF thất bại: " + e.getMessage());
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Đã xuất PDF")
                .setMessage("Hóa đơn đã được lưu thành tệp PDF. Bạn có muốn mở tệp ngay?")
                .setPositiveButton("Mở tệp", (d, w) -> moTepPdf(uri))
                .setNegativeButton("Đóng", null)
                .show();
    }

    private void moTepPdf(Uri uri) {
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(uri, "application/pdf");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            thongBao("Máy chưa có ứng dụng đọc PDF");
        }
    }

    /** Chia sẻ nội dung hóa đơn dạng văn bản qua Zalo, Messenger, SMS, Email... */
    private void chiaSe() {
        Intent gui = new Intent(Intent.ACTION_SEND);
        gui.setType("text/plain");
        gui.putExtra(Intent.EXTRA_SUBJECT, "Hóa đơn tiền phòng " + hoaDon.getTenPhong() + " - tháng " + hoaDon.getKy());
        gui.putExtra(Intent.EXTRA_TEXT, InvoiceExporter.taoVanBan(hoaDon));
        startActivity(Intent.createChooser(gui, "Gửi hóa đơn qua"));
    }

    private void xacNhanXoa() {
        new AlertDialog.Builder(this)
                .setTitle("Xóa hóa đơn")
                .setMessage("Xóa hóa đơn tháng " + hoaDon.getKy() + " của phòng " + hoaDon.getTenPhong() + "?")
                .setPositiveButton("Xóa", (d, w) -> {
                    hoaDonDao.delete(maHoaDon);
                    thongBao("Đã xóa hóa đơn");
                    finish();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
