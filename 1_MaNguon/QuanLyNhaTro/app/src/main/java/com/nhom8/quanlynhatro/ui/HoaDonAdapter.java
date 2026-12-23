package com.nhom8.quanlynhatro.ui;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom8.quanlynhatro.R;
import com.nhom8.quanlynhatro.model.HoaDon;
import com.nhom8.quanlynhatro.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

/** Adapter hiển thị danh sách hóa đơn. */
public class HoaDonAdapter extends RecyclerView.Adapter<HoaDonAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(HoaDon hoaDon);
    }

    private final List<HoaDon> danhSach = new ArrayList<>();
    private final OnItemClickListener listener;

    public HoaDonAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setData(List<HoaDon> ds) {
        danhSach.clear();
        danhSach.addAll(ds);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hoa_don, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        HoaDon hd = danhSach.get(position);
        h.tvPhong.setText(hd.getTenPhong() + " • " + hd.getTenKhu());
        h.tvKyKhach.setText("Tháng " + hd.getKy() + " • " + FormatUtils.khongNull(hd.getTenKhach()));
        h.tvTongTien.setText(FormatUtils.tien(hd.getTongTien()));

        int mau = hd.isDaThanhToan() ? R.color.trang_thai_xanh : R.color.trang_thai_do;
        h.tvTrangThai.setText(hd.isDaThanhToan() ? "Đã thanh toán" : "Chưa thanh toán");
        h.tvTrangThai.setTextColor(ContextCompat.getColor(h.itemView.getContext(), mau));

        h.itemView.setOnClickListener(v -> listener.onItemClick(hd));
    }

    @Override
    public int getItemCount() {
        return danhSach.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvPhong, tvKyKhach, tvTongTien, tvTrangThai;

        ViewHolder(@NonNull View v) {
            super(v);
            tvPhong = v.findViewById(R.id.tvPhong);
            tvKyKhach = v.findViewById(R.id.tvKyKhach);
            tvTongTien = v.findViewById(R.id.tvTongTien);
            tvTrangThai = v.findViewById(R.id.tvTrangThai);
        }
    }
}
