package com.nhom8.quanlynhatro.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.widget.SwitchCompat;

import com.nhom8.quanlynhatro.R;
import com.nhom8.quanlynhatro.data.KhuTroDao;
import com.nhom8.quanlynhatro.data.PhongTroDao;
import com.nhom8.quanlynhatro.model.KhuTro;
import com.nhom8.quanlynhatro.model.PhongTro;
import com.nhom8.quanlynhatro.util.FormUtils;
import com.nhom8.quanlynhatro.util.FormatUtils;

import java.time.LocalDate;
import java.util.List;

/** Thêm / sửa phòng trọ và thông tin khách thuê của phòng. */
public class PhongTroFormActivity extends BaseActivity {

    public static final String EXTRA_MA_PHONG = "maPhong";
    public static final String EXTRA_MA_KHU = "maKhu";

    private PhongTroDao phongTroDao;
    private PhongTro phongDangSua; // null = thêm mới
    private List<KhuTro> dsKhu;

    private Spinner spinnerKhu;
    private EditText edtTenPhong, edtDienTich, edtGiaThue, edtSoNguoiToiDa;
    private SwitchCompat switchDangThue;
    private LinearLayout layoutKhachThue;
    private TextView tvGoiYTraPhong;
    private EditText edtTenKhach, edtSdtKhach, edtCccd, edtNgayVao, edtSoNguoiO;

    private String ngayVaoIso; // ngày vào ở, dạng yyyy-MM-dd

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_phong_tro_form);

        phongTroDao = new PhongTroDao(this);
        anhXa();

        dsKhu = new KhuTroDao(this).getAll();
        if (dsKhu.isEmpty()) {
            thongBao("Hãy thêm khu trọ trước khi thêm phòng");
            finish();
            return;
        }
        ArrayAdapter<KhuTro> adapterKhu = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, dsKhu);
        adapterKhu.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerKhu.setAdapter(adapterKhu);

        int maPhong = getIntent().getIntExtra(EXTRA_MA_PHONG, 0);
        if (maPhong > 0) phongDangSua = phongTroDao.getById(maPhong);

        if (phongDangSua != null) {
            caiDatThanhTieuDe(getString(R.string.tieu_de_sua_phong));
            dienDuLieu(phongDangSua);
        } else {
            caiDatThanhTieuDe(getString(R.string.tieu_de_them_phong));
            chonKhu(getIntent().getIntExtra(EXTRA_MA_KHU, 0));
            edtSoNguoiToiDa.setText("2");
            switchDangThue.setChecked(false);
        }
        capNhatHienThiKhach();

        switchDangThue.setOnCheckedChangeListener((btn, dangThue) -> {
            capNhatHienThiKhach();
            if (dangThue && FormUtils.rong(edtSoNguoiO)) edtSoNguoiO.setText("1");
            if (dangThue && ngayVaoIso == null) datNgayVao(FormatUtils.homNayIso());
        });
        edtNgayVao.setOnClickListener(v -> chonNgayVao());
        findViewById(R.id.btnLuu).setOnClickListener(v -> luu());
    }

    private void anhXa() {
        spinnerKhu = findViewById(R.id.spinnerKhu);
        edtTenPhong = findViewById(R.id.edtTenPhong);
        edtDienTich = findViewById(R.id.edtDienTich);
        edtGiaThue = findViewById(R.id.edtGiaThue);
        edtSoNguoiToiDa = findViewById(R.id.edtSoNguoiToiDa);
        switchDangThue = findViewById(R.id.switchDangThue);
        layoutKhachThue = findViewById(R.id.layoutKhachThue);
        tvGoiYTraPhong = findViewById(R.id.tvGoiYTraPhong);
        edtTenKhach = findViewById(R.id.edtTenKhach);
        edtSdtKhach = findViewById(R.id.edtSdtKhach);
        edtCccd = findViewById(R.id.edtCccd);
        edtNgayVao = findViewById(R.id.edtNgayVao);
        edtSoNguoiO = findViewById(R.id.edtSoNguoiO);
    }

    private void chonKhu(int maKhu) {
        for (int i = 0; i < dsKhu.size(); i++) {
            if (dsKhu.get(i).getMaKhu() == maKhu) {
                spinnerKhu.setSelection(i);
                return;
            }
        }
    }

    private void dienDuLieu(PhongTro p) {
        chonKhu(p.getMaKhu());
        edtTenPhong.setText(p.getTenPhong());
        FormUtils.ghiSoThuc(edtDienTich, p.getDienTich());
        FormUtils.ghiSo(edtGiaThue, p.getGiaThue());
        FormUtils.ghiSo(edtSoNguoiToiDa, p.getSoNguoiToiDa());
        switchDangThue.setChecked(p.isDaThue());
        if (p.isDaThue()) {
            edtTenKhach.setText(p.getTenKhach());
            edtSdtKhach.setText(p.getSdtKhach());
            edtCccd.setText(p.getCccdKhach());
            datNgayVao(p.getNgayVao());
            FormUtils.ghiSo(edtSoNguoiO, p.getSoNguoiO());
        }
    }

    /** Ẩn / hiện phần nhập khách thuê theo công tắc "đang có người thuê". */
    private void capNhatHienThiKhach() {
        boolean dangThue = switchDangThue.isChecked();
        layoutKhachThue.setVisibility(dangThue ? View.VISIBLE : View.GONE);
        // Gợi ý cách trả phòng khi đang sửa một phòng đã có khách
        boolean coKhachCu = phongDangSua != null && phongDangSua.isDaThue();
        tvGoiYTraPhong.setVisibility(coKhachCu ? View.VISIBLE : View.GONE);
    }

    private void datNgayVao(String iso) {
        ngayVaoIso = iso;
        edtNgayVao.setText(FormatUtils.ngayHienThi(iso));
        edtNgayVao.setError(null);
    }

    private void chonNgayVao() {
        LocalDate d = FormatUtils.docNgay(ngayVaoIso);
        // DatePickerDialog dùng tháng tính từ 0, LocalDate dùng tháng tính từ 1
        new DatePickerDialog(this,
                (view, nam, thang0, ngay) -> datNgayVao(FormatUtils.ngayIso(nam, thang0 + 1, ngay)),
                d.getYear(), d.getMonthValue() - 1, d.getDayOfMonth()).show();
    }

    private boolean kiemTra() {
        KhuTro khu = (KhuTro) spinnerKhu.getSelectedItem();
        String tenPhong = FormUtils.text(edtTenPhong);
        int maBoQua = phongDangSua == null ? 0 : phongDangSua.getMaPhong();

        if (tenPhong.isEmpty()) return FormUtils.baoLoi(edtTenPhong, "Vui lòng nhập tên phòng");
        if (phongTroDao.tonTaiTenPhong(khu.getMaKhu(), tenPhong, maBoQua))
            return FormUtils.baoLoi(edtTenPhong, "Khu này đã có phòng tên " + tenPhong);
        if (FormUtils.docDouble(edtDienTich, 0) <= 0)
            return FormUtils.baoLoi(edtDienTich, "Diện tích phải lớn hơn 0");
        int toiDa = FormUtils.docInt(edtSoNguoiToiDa, 0);
        if (toiDa <= 0) return FormUtils.baoLoi(edtSoNguoiToiDa, "Ít nhất 1 người");
        if (FormUtils.docLong(edtGiaThue, 0) <= 0)
            return FormUtils.baoLoi(edtGiaThue, "Giá thuê phải lớn hơn 0");

        if (switchDangThue.isChecked()) {
            if (FormUtils.rong(edtTenKhach)) return FormUtils.baoLoi(edtTenKhach, "Vui lòng nhập tên khách thuê");
            if (!FormUtils.text(edtSdtKhach).matches("0\\d{9}"))
                return FormUtils.baoLoi(edtSdtKhach, "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0");
            String cccd = FormUtils.text(edtCccd);
            if (!cccd.isEmpty() && !cccd.matches("\\d{12}"))
                return FormUtils.baoLoi(edtCccd, "Số CCCD gồm đúng 12 chữ số");
            if (ngayVaoIso == null) {
                // Ô ngày không nhận focus (chỉ bấm để chọn) nên báo bằng Toast
                thongBao("Vui lòng chọn ngày vào ở");
                return false;
            }
            int soNguoi = FormUtils.docInt(edtSoNguoiO, 0);
            if (soNguoi < 1 || soNguoi > toiDa)
                return FormUtils.baoLoi(edtSoNguoiO, "Từ 1 đến " + toiDa + " người");
        }
        return true;
    }

    private void luu() {
        if (!kiemTra()) return;

        PhongTro p = phongDangSua != null ? phongDangSua : new PhongTro();
        KhuTro khu = (KhuTro) spinnerKhu.getSelectedItem();
        p.setMaKhu(khu.getMaKhu());
        p.setTenPhong(FormUtils.text(edtTenPhong));
        p.setDienTich(FormUtils.docDouble(edtDienTich, 0));
        p.setGiaThue(FormUtils.docLong(edtGiaThue, 0));
        p.setSoNguoiToiDa(FormUtils.docInt(edtSoNguoiToiDa, 1));

        if (switchDangThue.isChecked()) {
            p.setTrangThai(PhongTro.TRANG_THAI_DA_THUE);
            p.setTenKhach(FormUtils.text(edtTenKhach));
            p.setSdtKhach(FormUtils.text(edtSdtKhach));
            p.setCccdKhach(FormUtils.text(edtCccd));
            p.setNgayVao(ngayVaoIso);
            p.setSoNguoiO(FormUtils.docInt(edtSoNguoiO, 1));
        } else {
            p.traPhong();
        }

        boolean thanhCong = phongDangSua != null ? phongTroDao.update(p) > 0 : phongTroDao.insert(p) > 0;
        if (thanhCong) {
            thongBao(phongDangSua != null ? "Đã cập nhật phòng" : "Đã thêm phòng");
            finish();
        } else {
            thongBao("Lưu không thành công, vui lòng kiểm tra lại dữ liệu");
        }
    }
}
