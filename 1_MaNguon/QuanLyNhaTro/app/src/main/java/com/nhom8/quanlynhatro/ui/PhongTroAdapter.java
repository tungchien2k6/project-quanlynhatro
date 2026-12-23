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
import com.nhom8.quanlynhatro.model.PhongTro;
import com.nhom8.quanlynhatro.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

/** Adapter hiển thị danh sách phòng trọ kèm khách thuê. */
public class PhongTroAdapter extends RecyclerView.Adapter<PhongTroAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(PhongTro phongTro);
    }

    private final List<PhongTro> danhSach = new ArrayList<>();
    private final OnItemClickListener listener;

    public PhongTroAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setData(List<PhongTro> ds) {
        danhSach.clear();
        danhSach.addAll(ds);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_phong_tro, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        PhongTro p = danhSach.get(position);
        h.tvTenPhong.setText(p.getTenPhong());
        h.tvTenKhu.setText(p.getTenKhu());
        h.tvGiaThue.setText(FormatUtils.tien(p.getGiaThue()) + "/tháng • "
                + FormatUtils.soThuc(p.getDienTich()) + " m² • tối đa " + p.getSoNguoiToiDa() + " người");

        if (p.isDaThue()) {
            h.tvTrangThai.setText("Đang thuê");
            h.tvTrangThai.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.trang_thai_xanh));
            String khach = "Khách: " + p.getTenKhach();
            if (p.getSdtKhach() != null) khach += " • " + p.getSdtKhach();
            khach += " • " + p.getSoNguoiO() + " người";
            h.tvKhachThue.setText(khach);
        } else {
            h.tvTrangThai.setText("Còn trống");
            h.tvTrangThai.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.mau_nhan_dam));
            h.tvKhachThue.setText("Chưa có khách thuê");
        }

        h.itemView.setOnClickListener(v -> listener.onItemClick(p));
    }

    @Override
    public int getItemCount() {
        return danhSach.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTenPhong, tvTenKhu, tvTrangThai, tvGiaThue, tvKhachThue;

        ViewHolder(@NonNull View v) {
            super(v);
            tvTenPhong = v.findViewById(R.id.tvTenPhong);
            tvTenKhu = v.findViewById(R.id.tvTenKhu);
            tvTrangThai = v.findViewById(R.id.tvTrangThai);
            tvGiaThue = v.findViewById(R.id.tvGiaThue);
            tvKhachThue = v.findViewById(R.id.tvKhachThue);
        }
    }
}
