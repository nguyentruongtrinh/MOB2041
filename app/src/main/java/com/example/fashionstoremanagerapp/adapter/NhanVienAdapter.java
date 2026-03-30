package com.example.fashionstoremanagerapp.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fashionstoremanagerapp.model.NhanVien;
import com.example.fashionstoremanagerapp.R;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class NhanVienAdapter extends RecyclerView.Adapter<NhanVienAdapter.NhanVienViewHolder> {
    private Context context;
    private List<NhanVien> nhanVienList;
    private OnItemClickListener listener;

    public NhanVienAdapter(Context context, List<NhanVien> nhanVienList, OnItemClickListener listener) {
        this.context = context;
        this.nhanVienList = nhanVienList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NhanVienViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_nhanvien, parent, false);
        return new NhanVienViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NhanVienViewHolder holder, int position) {
        NhanVien nhanVien = nhanVienList.get(position);
        holder.tvMaNhanVien.setText("ID: " + nhanVien.getMaNhanVien());
        holder.tvTenNhanVien.setText("Tên: " + nhanVien.getTenNhanVien());
        holder.tvSoDienThoai.setText("SĐT: " + nhanVien.getSoDienThoai());

        // Định dạng lương thành định dạng VND
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
        String formattedLuong = formatter.format(nhanVien.getLuong()) + " VND";
        holder.tvLuong.setText("Lương: " + formattedLuong);

        // Kiểm tra URI hợp lệ và hiển thị hình ảnh
        if (nhanVien.getImageUri() != null && !nhanVien.getImageUri().isEmpty()) {
            try {
                Uri imageUri = Uri.parse(nhanVien.getImageUri());
                holder.ivNhanVien.setImageURI(imageUri);
            } catch (Exception e) {
                holder.ivNhanVien.setImageResource(R.drawable.profile); // Ảnh mặc định nếu lỗi
            }
        } else {
            holder.ivNhanVien.setImageResource(R.drawable.profile);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onItemClick(nhanVien);
            }
        });
    }



    @Override
    public int getItemCount() {
        return nhanVienList.size();
    }

    public void updateList(List<NhanVien> newList) {
        if (newList != null) {
            nhanVienList.clear();
            nhanVienList.addAll(newList);
            notifyDataSetChanged();
        }
    }


    public static class NhanVienViewHolder extends RecyclerView.ViewHolder {
        TextView tvMaNhanVien, tvTenNhanVien, tvSoDienThoai, tvLuong;
        ImageView ivNhanVien;

        public NhanVienViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMaNhanVien = itemView.findViewById(R.id.tvMaNhanVien);
            tvTenNhanVien = itemView.findViewById(R.id.tvTenNhanVien);
            tvSoDienThoai = itemView.findViewById(R.id.tvSoDienThoai);
            tvLuong = itemView.findViewById(R.id.tvLuong);
            ivNhanVien = itemView.findViewById(R.id.ivNhanVien);
        }
    }

    public interface OnItemClickListener {
        void onItemClick(NhanVien nhanVien);
    }
}




