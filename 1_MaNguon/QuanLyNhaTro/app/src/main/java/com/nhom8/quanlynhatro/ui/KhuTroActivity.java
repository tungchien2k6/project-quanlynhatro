package com.nhom8.quanlynhatro.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom8.quanlynhatro.R;
import com.nhom8.quanlynhatro.data.KhuTroDao;
import com.nhom8.quanlynhatro.model.KhuTro;

import java.util.List;

/** Màn hình danh sách khu trọ. */
public class KhuTroActivity extends BaseActivity {

    private KhuTroDao khuTroDao;
    private KhuTroAdapter adapter;
    private TextView tvTrong;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_khu_tro);
        caiDatThanhTieuDe(getString(R.string.tieu_de_khu_tro));

        khuTroDao = new KhuTroDao(this);
        tvTrong = findViewById(R.id.tvTrong);

        RecyclerView rv = findViewById(R.id.rvKhuTro);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new KhuTroAdapter(this::hienThiTuyChon);
        rv.setAdapter(adapter);

        findViewById(R.id.fabThem).setOnClickListener(v ->
                startActivity(new Intent(this, KhuTroFormActivity.class)));
    }

    /** Tải lại mỗi khi quay về màn hình (sau khi thêm / sửa / xóa). */
    @Override
    protected void onResume() {
        super.onResume();
        taiDuLieu();
    }

    private void taiDuLieu() {
        List<KhuTro> ds = khuTroDao.getAll();
        adapter.setData(ds);
        tvTrong.setVisibility(ds.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void hienThiTuyChon(KhuTro k) {
        String[] tuyChon = {"Xem danh sách phòng", "Sửa thông tin khu", "Xóa khu trọ"};
        new AlertDialog.Builder(this)
                .setTitle(k.getTenKhu())
                .setItems(tuyChon, (d, viTri) -> {
                    if (viTri == 0) {
                        Intent i = new Intent(this, PhongTroActivity.class);
                        i.putExtra(PhongTroActivity.EXTRA_MA_KHU, k.getMaKhu());
                        startActivity(i);
                    } else if (viTri == 1) {
                        Intent i = new Intent(this, KhuTroFormActivity.class);
                        i.putExtra(KhuTroFormActivity.EXTRA_MA_KHU, k.getMaKhu());
                        startActivity(i);
                    } else {
                        xacNhanXoa(k);
                    }
                })
                .show();
    }

    private void xacNhanXoa(KhuTro k) {
        String canhBao = k.getSoPhong() > 0
                ? "Khu này có " + k.getSoPhong() + " phòng. Xóa khu sẽ xóa luôn tất cả phòng và hóa đơn liên quan.\n\nBạn chắc chắn muốn xóa?"
                : "Bạn chắc chắn muốn xóa khu trọ này?";
        new AlertDialog.Builder(this)
                .setTitle("Xóa \"" + k.getTenKhu() + "\"")
                .setMessage(canhBao)
                .setPositiveButton("Xóa", (d, w) -> {
                    khuTroDao.delete(k.getMaKhu());
                    thongBao("Đã xóa khu trọ");
                    taiDuLieu();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
