package com.nhom8.quanlynhatro.ui;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom8.quanlynhatro.R;
import com.nhom8.quanlynhatro.model.KhuTro;
import com.nhom8.quanlynhatro.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

/** Adapter hiển thị danh sách khu trọ trong RecyclerView. */
public class KhuTroAdapter extends RecyclerView.Adapter<KhuTroAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(KhuTro khuTro);
    }

    private final List<KhuTro> danhSach = new ArrayList<>();
    private final OnItemClickListener listener;

    public KhuTroAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setData(List<KhuTro> ds) {
        danhSach.clear();
        danhSach.addAll(ds);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_khu_tro, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        KhuTro k = danhSach.get(position);
        h.tvTenKhu.setText(k.getTenKhu());
        h.tvDiaChi.setText(k.getDiaChi());

        String chuTro = k.getChuTro() == null ? "Chưa có thông tin chủ trọ" : "Chủ trọ: " + k.getChuTro();
        if (k.getSdtChuTro() != null) chuTro += " • " + k.getSdtChuTro();
        h.tvChuTro.setText(chuTro);

        h.tvDonGia.setText("Điện " + FormatUtils.tien(k.getGiaDien()) + "/kWh • Nước "
                + FormatUtils.tien(k.getGiaNuoc()) + "/m³ • DV " + FormatUtils.tien(k.getPhiDichVu()));
        h.tvSoPhong.setText(k.getSoPhong() + " phòng • " + k.getSoPhongTrong() + " trống");

        h.itemView.setOnClickListener(v -> listener.onItemClick(k));
    }

    @Override
    public int getItemCount() {
        return danhSach.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTenKhu, tvDiaChi, tvChuTro, tvDonGia, tvSoPhong;

        ViewHolder(@NonNull View v) {
            super(v);
            tvTenKhu = v.findViewById(R.id.tvTenKhu);
            tvDiaChi = v.findViewById(R.id.tvDiaChi);
            tvChuTro = v.findViewById(R.id.tvChuTro);
            tvDonGia = v.findViewById(R.id.tvDonGia);
            tvSoPhong = v.findViewById(R.id.tvSoPhong);
        }
    }
}
