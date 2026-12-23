package com.nhom8.quanlynhatro;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.nhom8.quanlynhatro.data.DatabaseHelper;
import com.nhom8.quanlynhatro.data.HoaDonDao;
import com.nhom8.quanlynhatro.data.KhuTroDao;
import com.nhom8.quanlynhatro.data.PhongTroDao;
import com.nhom8.quanlynhatro.ui.BaseActivity;
import com.nhom8.quanlynhatro.ui.HoaDonActivity;
import com.nhom8.quanlynhatro.ui.HoaDonFormActivity;
import com.nhom8.quanlynhatro.ui.KhuTroActivity;
import com.nhom8.quanlynhatro.ui.PhongTroActivity;
import com.nhom8.quanlynhatro.util.FormatUtils;

import java.time.LocalDate;

/**
 * Trang chủ: thống kê nhanh theo kỳ hóa đơn và các nút chuyển tới chức năng chính.
 */
public class MainActivity extends BaseActivity {

    private KhuTroDao khuTroDao;
    private PhongTroDao phongTroDao;
    private HoaDonDao hoaDonDao;

    private TextView tvKy;
    private TextView tvPhaiThu, tvDaThu, tvConNo, tvChuaThanhToan;
    private TextView tvSoKhu, tvSoPhong, tvDaThue, tvPhongTrong;

    // Kỳ đang xem thống kê
    private int thang;
    private int nam;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        khuTroDao = new KhuTroDao(this);
        phongTroDao = new PhongTroDao(this);
        hoaDonDao = new HoaDonDao(this);

        tvKy = findViewById(R.id.tvKy);
        tvPhaiThu = ganOThongKe(R.id.tkPhaiThu, "Tổng phải thu");
        tvDaThu = ganOThongKe(R.id.tkDaThu, "Đã thu");
        tvConNo = ganOThongKe(R.id.tkConNo, "Còn phải thu");
        tvChuaThanhToan = ganOThongKe(R.id.tkChuaThanhToan, "Hóa đơn chưa thanh toán");
        tvSoKhu = ganOThongKe(R.id.tkSoKhu, "Số khu trọ");
        tvSoPhong = ganOThongKe(R.id.tkSoPhong, "Tổng số phòng");
        tvDaThue = ganOThongKe(R.id.tkDaThue, "Đang cho thuê");
        tvPhongTrong = ganOThongKe(R.id.tkPhongTrong, "Phòng trống");

        chonKyMacDinh();

        findViewById(R.id.btnKyTruoc).setOnClickListener(v -> doiKy(-1));
        findViewById(R.id.btnKySau).setOnClickListener(v -> doiKy(1));
        findViewById(R.id.btnKhuTro).setOnClickListener(v -> moManHinh(KhuTroActivity.class));
        findViewById(R.id.btnPhongTro).setOnClickListener(v -> moManHinh(PhongTroActivity.class));
        findViewById(R.id.btnHoaDon).setOnClickListener(v -> moManHinh(HoaDonActivity.class));
        findViewById(R.id.btnLapHoaDon).setOnClickListener(v -> moManHinh(HoaDonFormActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        hienThiThongKe();
    }

    /** Mặc định xem kỳ mới nhất đã có hóa đơn; nếu chưa có hóa đơn nào thì xem tháng hiện tại. */
    private void chonKyMacDinh() {
        int[] ky = hoaDonDao.getKyMoiNhat();
        if (ky != null) {
            thang = ky[0];
            nam = ky[1];
        } else {
            LocalDate homNay = LocalDate.now();
            thang = homNay.getMonthValue();
            nam = homNay.getYear();
        }
    }

    private void doiKy(int buoc) {
        thang += buoc;
        if (thang < 1) {
            thang = 12;
            nam--;
        } else if (thang > 12) {
            thang = 1;
            nam++;
        }
        hienThiThongKe();
    }

    private void hienThiThongKe() {
        tvKy.setText("Tháng " + FormatUtils.ky(thang, nam));

        // {số hóa đơn, tổng phải thu, đã thu, số hóa đơn chưa thanh toán}
        long[] tk = hoaDonDao.thongKeKy(thang, nam);
        tvPhaiThu.setText(FormatUtils.tien(tk[1]));
        tvDaThu.setText(FormatUtils.tien(tk[2]));
        tvConNo.setText(FormatUtils.tien(tk[1] - tk[2]));
        tvChuaThanhToan.setText(tk[3] + " / " + tk[0]);

        int[] phong = phongTroDao.thongKe(); // {tổng, đang thuê}
        tvSoKhu.setText(String.valueOf(khuTroDao.count()));
        tvSoPhong.setText(String.valueOf(phong[0]));
        tvDaThue.setText(String.valueOf(phong[1]));
        tvPhongTrong.setText(String.valueOf(phong[0] - phong[1]));
    }

    /** Lấy ô thống kê (được include từ item_thong_ke.xml), đặt nhãn và trả về TextView hiển thị giá trị. */
    private TextView ganOThongKe(int idO, String nhan) {
        View o = findViewById(idO);
        TextView tvNhan = o.findViewById(R.id.tvNhanThongKe);
        tvNhan.setText(nhan);
        return o.findViewById(R.id.tvGiaTriThongKe);
    }

    private void moManHinh(Class<?> manHinh) {
        startActivity(new Intent(this, manHinh));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_khoi_phuc) {
            new AlertDialog.Builder(this)
                    .setTitle("Khôi phục dữ liệu mẫu")
                    .setMessage("Toàn bộ dữ liệu hiện tại sẽ bị xóa và thay bằng dữ liệu mẫu. Tiếp tục?")
                    .setPositiveButton("Khôi phục", (d, w) -> {
                        DatabaseHelper.getInstance(this).khoiPhucDuLieuMau();
                        chonKyMacDinh();
                        hienThiThongKe();
                        thongBao("Đã nạp lại dữ liệu mẫu");
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
