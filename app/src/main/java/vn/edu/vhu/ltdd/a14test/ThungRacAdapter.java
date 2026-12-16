package vn.edu.vhu.ltdd.a14test;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter cho màn hình Thùng rác.
 *
 * Cùng nguyên tắc với SinhVienAdapter: adapter chỉ báo sự kiện ra ngoài,
 * Activity quyết định hiện hộp thoại hay gọi DAO.
 */
public class ThungRacAdapter extends RecyclerView.Adapter<ThungRacAdapter.VH> {

    public interface OnSuKien {
        void onKhoiPhuc(SinhVien sv);
        void onXoaVinhVien(SinhVien sv);
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvHoTen, tvMaLop, tvEmail;
        final Button btnKhoiPhuc, btnXoaVinhVien;

        VH(@NonNull View itemView) {
            super(itemView);
            tvHoTen = itemView.findViewById(R.id.tvHoTen);
            tvMaLop = itemView.findViewById(R.id.tvMaLop);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            btnKhoiPhuc = itemView.findViewById(R.id.btnKhoiPhuc);
            btnXoaVinhVien = itemView.findViewById(R.id.btnXoaVinhVien);
        }
    }

    private final List<SinhVien> danhSach;
    private final OnSuKien suKien;

    public ThungRacAdapter(List<SinhVien> danhSach, OnSuKien suKien) {
        this.danhSach = danhSach;
        this.suKien = suKien;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_thung_rac, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        SinhVien sv = danhSach.get(position);
        holder.tvHoTen.setText(sv.getHoTen());
        holder.tvMaLop.setText(sv.getMaSv() + " · "
                + (sv.getLop() == null ? "—" : sv.getLop())
                + " · " + sv.diemHienThi() + " điểm");

        if (sv.getEmail() == null || sv.getEmail().trim().isEmpty()) {
            holder.tvEmail.setVisibility(View.GONE);
        } else {
            holder.tvEmail.setVisibility(View.VISIBLE);
            holder.tvEmail.setText(sv.getEmail());
        }

        holder.btnKhoiPhuc.setOnClickListener(v -> {
            int vt = holder.getBindingAdapterPosition();
            if (vt != RecyclerView.NO_POSITION && suKien != null) {
                suKien.onKhoiPhuc(danhSach.get(vt));
            }
        });
        holder.btnXoaVinhVien.setOnClickListener(v -> {
            int vt = holder.getBindingAdapterPosition();
            if (vt != RecyclerView.NO_POSITION && suKien != null) {
                suKien.onXoaVinhVien(danhSach.get(vt));
            }
        });
    }

    @Override
    public int getItemCount() {
        return danhSach.size();
    }
}
