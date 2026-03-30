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

import com.example.fashionstoremanagerapp.R;
import com.example.fashionstoremanagerapp.model.KhachHang;

import java.util.List;

public class KhachHangAdapter extends RecyclerView.Adapter<KhachHangAdapter.KhachHangViewHolder> {
    private Context context;
    private List<KhachHang> khachHangList;
    private OnItemClickListener listener;

    public KhachHangAdapter(Context context, List<KhachHang> khachHangList, OnItemClickListener listener) {
        this.context = context;
        this.khachHangList = khachHangList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public KhachHangViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_khachhang, parent, false);
        return new KhachHangViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull KhachHangViewHolder holder, int position) {
        KhachHang kh = khachHangList.get(position);
        holder.tvMaKhachHang.setText("Mã KH: "+String.valueOf(kh.getMaKhachHang()));
        holder.tvTenKhachHang.setText("Tên KH "+kh.getTenKhachHang());
        holder.tvDiaChi.setText("Địa Chỉ: "+kh.getDiaChi());
        holder.tvSoDienThoai.setText("SĐT: "+kh.getSoDienThoai());

        if (kh.getImageUri() != null && !kh.getImageUri().isEmpty()) {
            holder.ivKhachHang.setImageURI(Uri.parse(kh.getImageUri()));
        } else {
            holder.ivKhachHang.setImageResource(R.drawable.profile); // Ảnh mặc định nếu không có ảnh
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onItemClick(kh);
            }
        });

        holder.ivDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int adapterPosition = holder.getAdapterPosition();
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    listener.onDeleteClick(kh, adapterPosition);
                }
            }
        });
    }


    @Override
    public int getItemCount() {
        return khachHangList.size();
    }

    public void updateList(List<KhachHang> newList) {
        khachHangList.clear();
        khachHangList.addAll(newList);
        notifyDataSetChanged();
    }

    public static class KhachHangViewHolder extends RecyclerView.ViewHolder {
        TextView tvMaKhachHang;
        TextView tvTenKhachHang;
        TextView tvDiaChi;
        TextView tvSoDienThoai;
        ImageView ivKhachHang;
        ImageView ivDelete; // Khai báo ivDelete

        public KhachHangViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMaKhachHang = itemView.findViewById(R.id.tvMaKhachHang);
            tvTenKhachHang = itemView.findViewById(R.id.tvTenKhachHang);
            tvDiaChi = itemView.findViewById(R.id.tvDiaChi);
            tvSoDienThoai = itemView.findViewById(R.id.tvSoDienThoai);
            ivKhachHang = itemView.findViewById(R.id.ivKhachHang);
            ivDelete = itemView.findViewById(R.id.ivDelete); // Khởi tạo ivDelete
        }
    }
}


