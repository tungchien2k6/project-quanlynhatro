package com.nhom8.quanlynhatro.ui;

import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

/** Lớp cha cho các màn hình: nút quay lại trên thanh tiêu đề và hàm hiện thông báo ngắn. */
public abstract class BaseActivity extends AppCompatActivity {

    /** Hiện nút mũi tên quay lại và đặt tiêu đề cho màn hình. */
    protected void caiDatThanhTieuDe(String tieuDe) {
        ActionBar ab = getSupportActionBar();
        if (ab != null) {
            ab.setDisplayHomeAsUpEnabled(true);
            ab.setTitle(tieuDe);
        }
    }

    /** Nút quay lại chỉ đóng màn hình hiện tại, giữ nguyên trạng thái màn hình trước. */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    protected void thongBao(String noiDung) {
        Toast.makeText(this, noiDung, Toast.LENGTH_SHORT).show();
    }
}
