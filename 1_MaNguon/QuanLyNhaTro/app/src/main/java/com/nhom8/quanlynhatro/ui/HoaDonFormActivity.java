package com.nhom8.quanlynhatro.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.nhom8.quanlynhatro.R;
import com.nhom8.quanlynhatro.data.HoaDonDao;
import com.nhom8.quanlynhatro.data.KhuTroDao;
import com.nhom8.quanlynhatro.data.PhongTroDao;
import com.nhom8.quanlynhatro.model.HoaDon;
import com.nhom8.quanlynhatro.model.KhuTro;
import com.nhom8.quanlynhatro.model.PhongTro;
import com.nhom8.quanlynhatro.util.FormUtils;
import com.nhom8.quanlynhatro.util.FormatUtils;

import java.time.LocalDate;
import java.util.List;

/**
 * Lập / sửa hóa đơn.
 * - Chọn phòng: tự điền tiền phòng (theo phòng), đơn giá điện, nước, phí dịch vụ (theo khu).
 * - Chọn kỳ: tự điền chỉ số cũ = chỉ số mới của hóa đơn kỳ trước.
 * - Mọi thay đổi số liệu được tính tạm ngay lập tức.
 */
public class HoaDonFormActivity extends BaseActivity {

    public static final String EXTRA_MA_HOA_DON = "maHoaDon";
    public static final String EXTRA_MA_PHONG = "maPhong";

    private HoaDonDao hoaDonDao;
    private PhongTroDao phongTroDao;
    private KhuTroDao khuTroDao;

    private HoaDon hoaDonDangSua; // null = lập mới
    private List<PhongTro> dsPhong;

    // Ghi nhớ để không tự điền lại (ghi đè dữ liệu người dùng) khi Spinner gọi lại sự kiện
    private int maPhongDaApDung = -1;
    private String kyDaGoiY = "";

    private Spinner spinnerPhong, spinnerThang;
    private EditText edtNam, edtDienCu, edtDienMoi, edtNuocCu, edtNuocMoi;
    private EditText edtGiaDien, edtGiaNuoc, edtTienPhong, edtPhiDichVu, edtGhiChu;
    private TextView tvGoiY, tvTienDien, tvTienNuoc, tvTongTien;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hoa_don_form);

        hoaDonDao = new HoaDonDao(this);
        phongTroDao = new PhongTroDao(this);
        khuTroDao = new KhuTroDao(this);
        anhXa();

        int maHoaDon = getIntent().getIntExtra(EXTRA_MA_HOA_DON, 0);
        if (maHoaDon > 0) hoaDonDangSua = hoaDonDao.getById(maHoaDon);

        // Chỉ lập hóa đơn cho phòng đang thuê; khi sửa thì vẫn phải có phòng của hóa đơn đó
        dsPhong = phongTroDao.getPhongDangThue();
        if (hoaDonDangSua != null && timViTriPhong(hoaDonDangSua.getMaPhong()) < 0) {
            PhongTro p = phongTroDao.getById(hoaDonDangSua.getMaPhong());
            if (p != null) dsPhong.add(0, p);
        }
        if (dsPhong.isEmpty()) {
            thongBao("Chưa có phòng nào đang cho thuê để lập hóa đơn");
            finish();
            return;
        }

        ArrayAdapter<PhongTro> adapterPhong = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, dsPhong);
        adapterPhong.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPhong.setAdapter(adapterPhong);

        String[] thang = new String[12];
        for (int i = 0; i < 12; i++) thang[i] = "Tháng " + (i + 1);
        ArrayAdapter<String> adapterThang = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, thang);
        adapterThang.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerThang.setAdapter(adapterThang);

        if (hoaDonDangSua != null) {
            caiDatThanhTieuDe(getString(R.string.tieu_de_sua_hoa_don));
            dienDuLieu(hoaDonDangSua);
            spinnerPhong.setEnabled(false); // không cho đổi phòng của hóa đơn đã lập
            maPhongDaApDung = hoaDonDangSua.getMaPhong();
        } else {
            caiDatThanhTieuDe(getString(R.string.tieu_de_lap_hoa_don));
            LocalDate homNay = LocalDate.now();
            spinnerThang.setSelection(homNay.getMonthValue() - 1);
            edtNam.setText(String.valueOf(homNay.getYear()));
            int viTri = timViTriPhong(getIntent().getIntExtra(EXTRA_MA_PHONG, 0));
            spinnerPhong.setSelection(Math.max(viTri, 0));
            apDungThongTinPhong();
        }

        ganSuKien();
        tinhTamTinh();
        findViewById(R.id.btnLuu).setOnClickListener(v -> luu());
    }

    private void anhXa() {
        spinnerPhong = findViewById(R.id.spinnerPhong);
        spinnerThang = findViewById(R.id.spinnerThang);
        edtNam = findViewById(R.id.edtNam);
        edtDienCu = findViewById(R.id.edtDienCu);
        edtDienMoi = findViewById(R.id.edtDienMoi);
        edtNuocCu = findViewById(R.id.edtNuocCu);
        edtNuocMoi = findViewById(R.id.edtNuocMoi);
        edtGiaDien = findViewById(R.id.edtGiaDien);
        edtGiaNuoc = findViewById(R.id.edtGiaNuoc);
        edtTienPhong = findViewById(R.id.edtTienPhong);
        edtPhiDichVu = findViewById(R.id.edtPhiDichVu);
        edtGhiChu = findViewById(R.id.edtGhiChu);
        tvGoiY = findViewById(R.id.tvGoiY);
        tvTienDien = findViewById(R.id.tvTienDien);
        tvTienNuoc = findViewById(R.id.tvTienNuoc);
        tvTongTien = findViewById(R.id.tvTongTien);
    }

    private void ganSuKien() {
        spinnerPhong.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (hoaDonDangSua == null) apDungThongTinPhong();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        spinnerThang.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                goiYChiSoCu();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Đổi năm -> gợi ý lại chỉ số cũ; đổi bất kỳ số liệu nào -> tính lại tạm tính
        edtNam.addTextChangedListener(new KhiDoiChu(this::goiYChiSoCu));
        EditText[] oSoLieu = {edtDienCu, edtDienMoi, edtNuocCu, edtNuocMoi,
                edtGiaDien, edtGiaNuoc, edtTienPhong, edtPhiDichVu};
        for (EditText e : oSoLieu) e.addTextChangedListener(new KhiDoiChu(this::tinhTamTinh));
    }

    private int timViTriPhong(int maPhong) {
        for (int i = 0; i < dsPhong.size(); i++) {
            if (dsPhong.get(i).getMaPhong() == maPhong) return i;
        }
        return -1;
    }

    private PhongTro phongDangChon() {
        return (PhongTro) spinnerPhong.getSelectedItem();
    }

    private void dienDuLieu(HoaDon h) {
        spinnerPhong.setSelection(Math.max(timViTriPhong(h.getMaPhong()), 0));
        spinnerThang.setSelection(h.getThang() - 1);
        edtNam.setText(String.valueOf(h.getNam()));
        FormUtils.ghiSo(edtDienCu, h.getChiSoDienCu());
        FormUtils.ghiSo(edtDienMoi, h.getChiSoDienMoi());
        FormUtils.ghiSo(edtNuocCu, h.getChiSoNuocCu());
        FormUtils.ghiSo(edtNuocMoi, h.getChiSoNuocMoi());
        FormUtils.ghiSo(edtGiaDien, h.getDonGiaDien());
        FormUtils.ghiSo(edtGiaNuoc, h.getDonGiaNuoc());
        FormUtils.ghiSo(edtTienPhong, h.getTienPhong());
        FormUtils.ghiSo(edtPhiDichVu, h.getPhiDichVu());
        edtGhiChu.setText(h.getGhiChu());
        tvGoiY.setText("Đang sửa hóa đơn lập ngày " + FormatUtils.ngayHienThi(h.getNgayLap())
                + ". Đơn giá giữ nguyên như lúc lập, không tự đổi theo giá mới của khu.");
    }

    /** Điền tiền phòng và đơn giá theo phòng / khu đang chọn. */
    private void apDungThongTinPhong() {
        PhongTro p = phongDangChon();
        if (p == null || p.getMaPhong() == maPhongDaApDung) return;
        maPhongDaApDung = p.getMaPhong();

        FormUtils.ghiSo(edtTienPhong, p.getGiaThue());
        KhuTro k = khuTroDao.getById(p.getMaKhu());
        if (k != null) {
            FormUtils.ghiSo(edtGiaDien, k.getGiaDien());
            FormUtils.ghiSo(edtGiaNuoc, k.getGiaNuoc());
            FormUtils.ghiSo(edtPhiDichVu, k.getPhiDichVu());
        }
        goiYChiSoCu();
    }

    /** Tự điền chỉ số cũ từ hóa đơn kỳ trước và cảnh báo nếu kỳ này đã có hóa đơn. */
    private void goiYChiSoCu() {
        if (hoaDonDangSua != null) return;
        PhongTro p = phongDangChon();
        int thang = spinnerThang.getSelectedItemPosition() + 1;
        int nam = FormUtils.docInt(edtNam, 0);
        if (p == null || thang < 1 || nam < 2000) return;

        String ky = p.getMaPhong() + "-" + thang + "-" + nam;
        if (ky.equals(kyDaGoiY)) return;
        kyDaGoiY = ky;

        StringBuilder goiY = new StringBuilder();
        HoaDon kyTruoc = hoaDonDao.getHoaDonKyTruoc(p.getMaPhong(), thang, nam);
        if (kyTruoc != null) {
            FormUtils.ghiSo(edtDienCu, kyTruoc.getChiSoDienMoi());
            FormUtils.ghiSo(edtNuocCu, kyTruoc.getChiSoNuocMoi());
            goiY.append("Chỉ số cũ được lấy từ hóa đơn tháng ").append(kyTruoc.getKy()).append(".");
        } else {
            edtDienCu.setText("");
            edtNuocCu.setText("");
            goiY.append("Phòng chưa có hóa đơn kỳ trước, vui lòng nhập chỉ số cũ.");
        }
        if (hoaDonDao.tonTai(p.getMaPhong(), thang, nam, 0)) {
            goiY.append("\n⚠ Phòng này đã có hóa đơn tháng ").append(FormatUtils.ky(thang, nam)).append(".");
        }
        tvGoiY.setText(goiY);
    }

    /** Đọc số liệu đang nhập thành đối tượng HoaDon (ô trống được tính là 0). */
    private HoaDon docSoLieu() {
        HoaDon h = new HoaDon();
        h.setChiSoDienCu(FormUtils.docInt(edtDienCu, 0));
        h.setChiSoDienMoi(FormUtils.docInt(edtDienMoi, 0));
        h.setChiSoNuocCu(FormUtils.docInt(edtNuocCu, 0));
        h.setChiSoNuocMoi(FormUtils.docInt(edtNuocMoi, 0));
        h.setDonGiaDien(FormUtils.docLong(edtGiaDien, 0));
        h.setDonGiaNuoc(FormUtils.docLong(edtGiaNuoc, 0));
        h.setTienPhong(FormUtils.docLong(edtTienPhong, 0));
        h.setPhiDichVu(FormUtils.docLong(edtPhiDichVu, 0));
        return h;
    }

    /** Cập nhật khung "Tạm tính" theo số liệu hiện tại. */
    private void tinhTamTinh() {
        HoaDon h = docSoLieu();
        tvTienDien.setText("Tiền điện: " + FormatUtils.so(h.getSoDien()) + " kWh × "
                + FormatUtils.tien(h.getDonGiaDien()) + " = " + FormatUtils.tien(h.getTienDien()));
        tvTienNuoc.setText("Tiền nước: " + FormatUtils.so(h.getSoNuoc()) + " m³ × "
                + FormatUtils.tien(h.getDonGiaNuoc()) + " = " + FormatUtils.tien(h.getTienNuoc()));
        tvTongTien.setText(FormatUtils.tien(h.tinhTongTien()));
    }

    private boolean kiemTra() {
        int nam = FormUtils.docInt(edtNam, 0);
        if (nam < 2000 || nam > 2100) return FormUtils.baoLoi(edtNam, "Năm không hợp lệ");

        EditText[] batBuoc = {edtDienCu, edtDienMoi, edtNuocCu, edtNuocMoi, edtGiaDien, edtGiaNuoc, edtTienPhong};
        for (EditText e : batBuoc) {
            if (FormUtils.rong(e)) return FormUtils.baoLoi(e, "Không được để trống");
        }

        HoaDon h = docSoLieu();
        if (h.getSoDien() < 0)
            return FormUtils.baoLoi(edtDienMoi, "Phải ≥ chỉ số cũ (" + h.getChiSoDienCu() + ")");
        if (h.getSoNuoc() < 0)
            return FormUtils.baoLoi(edtNuocMoi, "Phải ≥ chỉ số cũ (" + h.getChiSoNuocCu() + ")");
        if (h.getTienPhong() <= 0) return FormUtils.baoLoi(edtTienPhong, "Tiền phòng phải lớn hơn 0");

        PhongTro p = phongDangChon();
        int thang = spinnerThang.getSelectedItemPosition() + 1;
        int maBoQua = hoaDonDangSua == null ? 0 : hoaDonDangSua.getMaHoaDon();
        if (hoaDonDao.tonTai(p.getMaPhong(), thang, nam, maBoQua)) {
            new AlertDialog.Builder(this)
                    .setTitle("Trùng hóa đơn")
                    .setMessage("Phòng " + p.getTenPhong() + " đã có hóa đơn tháng " + FormatUtils.ky(thang, nam)
                            + ". Mỗi phòng chỉ có một hóa đơn cho mỗi tháng.")
                    .setPositiveButton("Đã hiểu", null)
                    .show();
            return false;
        }
        return true;
    }

    private void luu() {
        if (!kiemTra()) return;

        PhongTro p = phongDangChon();
        HoaDon h = docSoLieu();
        h.setThang(spinnerThang.getSelectedItemPosition() + 1);
        h.setNam(FormUtils.docInt(edtNam, 0));
        h.setGhiChu(FormUtils.text(edtGhiChu));

        if (hoaDonDangSua != null) {
            // Giữ nguyên các thông tin không sửa trên form
            h.setMaHoaDon(hoaDonDangSua.getMaHoaDon());
            h.setMaPhong(hoaDonDangSua.getMaPhong());
            h.setTenKhach(hoaDonDangSua.getTenKhach());
            h.setNgayLap(hoaDonDangSua.getNgayLap());
            h.setDaThanhToan(hoaDonDangSua.isDaThanhToan());
            h.setNgayThanhToan(hoaDonDangSua.getNgayThanhToan());
            if (hoaDonDao.update(h) > 0) {
                thongBao("Đã cập nhật hóa đơn");
                finish();
            } else {
                thongBao("Cập nhật không thành công");
            }
        } else {
            h.setMaPhong(p.getMaPhong());
            h.setTenKhach(p.getTenKhach()); // lưu lại tên khách tại thời điểm lập
            h.setNgayLap(FormatUtils.homNayIso());
            long maMoi = hoaDonDao.insert(h);
            if (maMoi > 0) {
                thongBao("Đã lập hóa đơn");
                Intent i = new Intent(this, HoaDonDetailActivity.class);
                i.putExtra(HoaDonDetailActivity.EXTRA_MA_HOA_DON, (int) maMoi);
                startActivity(i);
                finish();
            } else {
                thongBao("Lập hóa đơn không thành công");
            }
        }
    }

    /** TextWatcher rút gọn: chỉ quan tâm sự kiện sau khi chữ thay đổi. */
    private static class KhiDoiChu implements TextWatcher {
        private final Runnable hanhDong;

        KhiDoiChu(Runnable hanhDong) {
            this.hanhDong = hanhDong;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            hanhDong.run();
        }
    }
}
