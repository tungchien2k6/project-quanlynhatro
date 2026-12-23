package com.nhom8.quanlynhatro.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom8.quanlynhatro.R;
import com.nhom8.quanlynhatro.data.HoaDonDao;
import com.nhom8.quanlynhatro.data.PhongTroDao;
import com.nhom8.quanlynhatro.model.HoaDon;
import com.nhom8.quanlynhatro.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

/** Danh sách hóa đơn, lọc theo kỳ (tháng/năm) và trạng thái thanh toán. */
public class HoaDonActivity extends BaseActivity {

    private static final String[] LOC_TRANG_THAI = {"Mọi trạng thái", "Chưa thanh toán", "Đã thanh toán"};

    private HoaDonDao hoaDonDao;
    private HoaDonAdapter adapter;
    private Spinner spinnerKy, spinnerTrangThai;
    private TextView tvTongKet, tvTrong;

    private List<int[]> dsKy = new ArrayList<>(); // mỗi phần tử {thang, nam}

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hoa_don);
        caiDatThanhTieuDe(getString(R.string.tieu_de_hoa_don));

        hoaDonDao = new HoaDonDao(this);
        spinnerKy = findViewById(R.id.spinnerKy);
        spinnerTrangThai = findViewById(R.id.spinnerTrangThai);
        tvTongKet = findViewById(R.id.tvTongKet);
        tvTrong = findViewById(R.id.tvTrong);

        RecyclerView rv = findViewById(R.id.rvHoaDon);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HoaDonAdapter(hd -> {
            Intent i = new Intent(this, HoaDonDetailActivity.class);
            i.putExtra(HoaDonDetailActivity.EXTRA_MA_HOA_DON, hd.getMaHoaDon());
            startActivity(i);
        });
        rv.setAdapter(adapter);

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
        spinnerKy.setOnItemSelectedListener(khiChon);
        spinnerTrangThai.setOnItemSelectedListener(khiChon);

        findViewById(R.id.fabThem).setOnClickListener(v -> {
            if (new PhongTroDao(this).getPhongDangThue().isEmpty()) {
                thongBao("Chưa có phòng nào đang cho thuê để lập hóa đơn");
                return;
            }
            startActivity(new Intent(this, HoaDonFormActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        napDanhSachKy();   // có thể vừa thêm hóa đơn của kỳ mới
        taiDuLieu();
    }

    /** Nạp danh sách kỳ vào Spinner, giữ nguyên kỳ đang chọn nếu còn tồn tại. */
    private void napDanhSachKy() {
        int[] kyDangChon = kyDangChon();
        dsKy = hoaDonDao.getDanhSachKy();

        List<String> nhan = new ArrayList<>();
        nhan.add("Tất cả các kỳ");
        int viTriChon = 0;
        for (int i = 0; i < dsKy.size(); i++) {
            int[] ky = dsKy.get(i);
            nhan.add("Tháng " + FormatUtils.ky(ky[0], ky[1]));
            if (kyDangChon != null && ky[0] == kyDangChon[0] && ky[1] == kyDangChon[1]) viTriChon = i + 1;
        }
        ArrayAdapter<String> a = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nhan);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerKy.setAdapter(a);
        spinnerKy.setSelection(viTriChon);
    }

    /** Kỳ đang chọn {thang, nam}, hoặc null nếu chọn "Tất cả các kỳ". */
    private int[] kyDangChon() {
        int viTri = spinnerKy.getSelectedItemPosition();
        if (viTri <= 0 || viTri - 1 >= dsKy.size()) return null;
        return dsKy.get(viTri - 1);
    }

    private void taiDuLieu() {
        int[] ky = kyDangChon();
        int viTriTT = spinnerTrangThai.getSelectedItemPosition();
        int trangThai = viTriTT == 1 ? 0 : viTriTT == 2 ? 1 : HoaDonDao.LOC_TAT_CA;

        List<HoaDon> ds = hoaDonDao.timKiem(ky == null ? 0 : ky[0], ky == null ? 0 : ky[1], trangThai);
        adapter.setData(ds);

        long tong = 0, chuaThu = 0;
        for (HoaDon h : ds) {
            tong += h.getTongTien();
            if (!h.isDaThanhToan()) chuaThu += h.getTongTien();
        }
        tvTongKet.setText(ds.size() + " hóa đơn • Tổng " + FormatUtils.tien(tong)
                + " • Chưa thu " + FormatUtils.tien(chuaThu));
        tvTrong.setVisibility(ds.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
