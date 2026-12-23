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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom8.quanlynhatro.R;
import com.nhom8.quanlynhatro.data.KhuTroDao;
import com.nhom8.quanlynhatro.data.PhongTroDao;
import com.nhom8.quanlynhatro.model.KhuTro;
import com.nhom8.quanlynhatro.model.PhongTro;

import java.util.ArrayList;
import java.util.List;

/** Danh sách phòng trọ, lọc theo khu / trạng thái và tìm kiếm theo tên phòng, khách, SĐT. */
public class PhongTroActivity extends BaseActivity {

    public static final String EXTRA_MA_KHU = "maKhu";

    private static final String[] LOC_TRANG_THAI = {"Tất cả", "Đang thuê", "Còn trống"};

    private PhongTroDao phongTroDao;
    private PhongTroAdapter adapter;

    private Spinner spinnerKhu, spinnerTrangThai;
    private EditText edtTimKiem;
    private TextView tvTongKet, tvTrong;
    private final List<KhuTro> dsKhu = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_phong_tro);
        caiDatThanhTieuDe(getString(R.string.tieu_de_phong_tro));

        phongTroDao = new PhongTroDao(this);
        spinnerKhu = findViewById(R.id.spinnerKhu);
        spinnerTrangThai = findViewById(R.id.spinnerTrangThai);
        edtTimKiem = findViewById(R.id.edtTimKiem);
        tvTongKet = findViewById(R.id.tvTongKet);
        tvTrong = findViewById(R.id.tvTrong);

        RecyclerView rv = findViewById(R.id.rvPhongTro);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PhongTroAdapter(this::hienThiTuyChon);
        rv.setAdapter(adapter);

        caiDatBoLoc();

        findViewById(R.id.fabThem).setOnClickListener(v -> themPhong());
    }

    @Override
    protected void onResume() {
        super.onResume();
        taiDuLieu();
    }

    private void caiDatBoLoc() {
        // Phần tử đầu tiên (mã 0) nghĩa là "tất cả khu"
        dsKhu.add(new KhuTro(0, "Tất cả khu"));
        dsKhu.addAll(new KhuTroDao(this).getAll());
        ArrayAdapter<KhuTro> adapterKhu = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, dsKhu);
        adapterKhu.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerKhu.setAdapter(adapterKhu);

        // Nếu mở từ màn hình khu trọ thì chọn sẵn khu đó
        int maKhu = getIntent().getIntExtra(EXTRA_MA_KHU, 0);
        for (int i = 0; i < dsKhu.size(); i++) {
            if (dsKhu.get(i).getMaKhu() == maKhu) spinnerKhu.setSelection(i);
        }

        ArrayAdapter<String> adapterTT = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, LOC_TRANG_THAI);
        adapterTT.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTrangThai.setAdapter(adapterTT);

        AdapterView.OnItemSelectedListener khiChon = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                taiDuLieu();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        spinnerKhu.setOnItemSelectedListener(khiChon);
        spinnerTrangThai.setOnItemSelectedListener(khiChon);

        edtTimKiem.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                taiDuLieu();
            }
        });
    }

    private int maKhuDangLoc() {
        KhuTro k = (KhuTro) spinnerKhu.getSelectedItem();
        return k == null ? 0 : k.getMaKhu();
    }

    private void taiDuLieu() {
        int viTriTT = spinnerTrangThai.getSelectedItemPosition();
        int trangThai = viTriTT == 1 ? PhongTro.TRANG_THAI_DA_THUE
                : viTriTT == 2 ? PhongTro.TRANG_THAI_TRONG
                : PhongTroDao.LOC_TAT_CA;

        List<PhongTro> ds = phongTroDao.timKiem(maKhuDangLoc(), trangThai, edtTimKiem.getText().toString());
        adapter.setData(ds);

        int dangThue = 0;
        for (PhongTro p : ds) if (p.isDaThue()) dangThue++;
        tvTongKet.setText(ds.size() + " phòng • " + dangThue + " đang thuê • " + (ds.size() - dangThue) + " trống");
        tvTrong.setVisibility(ds.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void themPhong() {
        if (dsKhu.size() <= 1) {
            thongBao("Hãy thêm khu trọ trước khi thêm phòng");
            return;
        }
        Intent i = new Intent(this, PhongTroFormActivity.class);
        i.putExtra(PhongTroFormActivity.EXTRA_MA_KHU, maKhuDangLoc());
        startActivity(i);
    }

    private void hienThiTuyChon(PhongTro p) {
        List<String> tuyChon = new ArrayList<>();
        tuyChon.add("Sửa thông tin phòng / khách thuê");
        if (p.isDaThue()) tuyChon.add("Lập hóa đơn cho phòng này");
        tuyChon.add("Xóa phòng");

        new AlertDialog.Builder(this)
                .setTitle(p.getTenPhong() + " - " + p.getTenKhu())
                .setItems(tuyChon.toArray(new String[0]), (d, viTri) -> {
                    String chon = tuyChon.get(viTri);
                    if (chon.startsWith("Sửa")) {
                        Intent i = new Intent(this, PhongTroFormActivity.class);
                        i.putExtra(PhongTroFormActivity.EXTRA_MA_PHONG, p.getMaPhong());
                        startActivity(i);
                    } else if (chon.startsWith("Lập")) {
                        Intent i = new Intent(this, HoaDonFormActivity.class);
                        i.putExtra(HoaDonFormActivity.EXTRA_MA_PHONG, p.getMaPhong());
                        startActivity(i);
                    } else {
                        xacNhanXoa(p);
                    }
                })
                .show();
    }

    private void xacNhanXoa(PhongTro p) {
        int soHoaDon = phongTroDao.demHoaDon(p.getMaPhong());
        String canhBao = soHoaDon > 0
                ? "Phòng này có " + soHoaDon + " hóa đơn. Xóa phòng sẽ xóa luôn các hóa đơn đó.\n\nBạn chắc chắn muốn xóa?"
                : "Bạn chắc chắn muốn xóa phòng này?";
        new AlertDialog.Builder(this)
                .setTitle("Xóa phòng " + p.getTenPhong())
                .setMessage(canhBao)
                .setPositiveButton("Xóa", (d, w) -> {
                    phongTroDao.delete(p.getMaPhong());
                    thongBao("Đã xóa phòng");
                    taiDuLieu();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
