package com.nhom8.quanlynhatro.ui;

import android.os.Bundle;
import android.widget.EditText;

import com.nhom8.quanlynhatro.R;
import com.nhom8.quanlynhatro.data.KhuTroDao;
import com.nhom8.quanlynhatro.model.KhuTro;
import com.nhom8.quanlynhatro.util.FormUtils;

/** Màn hình thêm mới / sửa khu trọ (dùng chung một layout). */
public class KhuTroFormActivity extends BaseActivity {

    public static final String EXTRA_MA_KHU = "maKhu";

    private KhuTroDao khuTroDao;
    private KhuTro khuDangSua; // null = đang thêm mới

    private EditText edtTenKhu, edtDiaChi, edtChuTro, edtSdtChuTro;
    private EditText edtGiaDien, edtGiaNuoc, edtPhiDichVu, edtGhiChu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_khu_tro_form);

        khuTroDao = new KhuTroDao(this);
        edtTenKhu = findViewById(R.id.edtTenKhu);
        edtDiaChi = findViewById(R.id.edtDiaChi);
        edtChuTro = findViewById(R.id.edtChuTro);
        edtSdtChuTro = findViewById(R.id.edtSdtChuTro);
        edtGiaDien = findViewById(R.id.edtGiaDien);
        edtGiaNuoc = findViewById(R.id.edtGiaNuoc);
        edtPhiDichVu = findViewById(R.id.edtPhiDichVu);
        edtGhiChu = findViewById(R.id.edtGhiChu);

        int maKhu = getIntent().getIntExtra(EXTRA_MA_KHU, 0);
        if (maKhu > 0) khuDangSua = khuTroDao.getById(maKhu);

        if (khuDangSua != null) {
            caiDatThanhTieuDe(getString(R.string.tieu_de_sua_khu));
            dienDuLieu(khuDangSua);
        } else {
            caiDatThanhTieuDe(getString(R.string.tieu_de_them_khu));
            // Giá gợi ý phổ biến cho nhà trọ
            edtGiaDien.setText("3500");
            edtGiaNuoc.setText("15000");
            edtPhiDichVu.setText("100000");
        }

        findViewById(R.id.btnLuu).setOnClickListener(v -> luu());
    }

    private void dienDuLieu(KhuTro k) {
        edtTenKhu.setText(k.getTenKhu());
        edtDiaChi.setText(k.getDiaChi());
        edtChuTro.setText(k.getChuTro());
        edtSdtChuTro.setText(k.getSdtChuTro());
        FormUtils.ghiSo(edtGiaDien, k.getGiaDien());
        FormUtils.ghiSo(edtGiaNuoc, k.getGiaNuoc());
        FormUtils.ghiSo(edtPhiDichVu, k.getPhiDichVu());
        edtGhiChu.setText(k.getGhiChu());
    }

    private boolean kiemTra() {
        String ten = FormUtils.text(edtTenKhu);
        int maBoQua = khuDangSua == null ? 0 : khuDangSua.getMaKhu();
        if (ten.isEmpty()) return FormUtils.baoLoi(edtTenKhu, "Vui lòng nhập tên khu trọ");
        if (khuTroDao.tonTaiTenKhu(ten, maBoQua)) return FormUtils.baoLoi(edtTenKhu, "Tên khu trọ đã tồn tại");
        if (FormUtils.rong(edtDiaChi)) return FormUtils.baoLoi(edtDiaChi, "Vui lòng nhập địa chỉ");

        String sdt = FormUtils.text(edtSdtChuTro);
        if (!sdt.isEmpty() && !sdt.matches("0\\d{9}"))
            return FormUtils.baoLoi(edtSdtChuTro, "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0");

        if (FormUtils.rong(edtGiaDien)) return FormUtils.baoLoi(edtGiaDien, "Vui lòng nhập giá điện");
        if (FormUtils.rong(edtGiaNuoc)) return FormUtils.baoLoi(edtGiaNuoc, "Vui lòng nhập giá nước");
        return true;
    }

    private void luu() {
        if (!kiemTra()) return;

        KhuTro k = khuDangSua != null ? khuDangSua : new KhuTro();
        k.setTenKhu(FormUtils.text(edtTenKhu));
        k.setDiaChi(FormUtils.text(edtDiaChi));
        k.setChuTro(FormUtils.text(edtChuTro));
        k.setSdtChuTro(FormUtils.text(edtSdtChuTro));
        k.setGiaDien(FormUtils.docLong(edtGiaDien, 0));
        k.setGiaNuoc(FormUtils.docLong(edtGiaNuoc, 0));
        k.setPhiDichVu(FormUtils.docLong(edtPhiDichVu, 0));
        k.setGhiChu(FormUtils.text(edtGhiChu));

        boolean thanhCong = khuDangSua != null ? khuTroDao.update(k) > 0 : khuTroDao.insert(k) > 0;
        if (thanhCong) {
            thongBao(khuDangSua != null ? "Đã cập nhật khu trọ" : "Đã thêm khu trọ");
            finish();
        } else {
            thongBao("Lưu không thành công, vui lòng kiểm tra lại dữ liệu");
        }
    }
}
