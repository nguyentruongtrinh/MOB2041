package com.example.fashionstoremanagerapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fashionstoremanagerapp.model.Loai;
import com.example.fashionstoremanagerapp.R;

import java.util.List;

public class LoaiAdapter extends RecyclerView.Adapter<LoaiAdapter.LoaiViewHolder> {
    private Context context;
    private List<Loai> loaiList;
    private OnItemClickListener listener; // Khai báo biến listener

    public interface OnItemClickListener {
        void onItemClick(Loai loai);
    }

    public LoaiAdapter(Context context, List<Loai> loaiList, OnItemClickListener listener) {
        this.context = context;
        this.loaiList = loaiList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public LoaiViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_loai, parent, false);
        return new LoaiViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LoaiViewHolder holder, int position) {
        Loai loai = loaiList.get(position);
        holder.tvMaLoai.setText("ID: " + loai.getMaLoai());
        holder.tvTenLoai.setText("Loại: " + loai.getTenLoai());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onItemClick(loai);
            }
        });
    }

    @Override
    public int getItemCount() {
        return loaiList.size();
    }

    public void updateList(List<Loai> newList) {
        loaiList.clear();
        loaiList.addAll(newList);
        notifyDataSetChanged();
    }

    public Loai getItem(int position) {
        return loaiList.get(position);
    }


    public static class LoaiViewHolder extends RecyclerView.ViewHolder {
        TextView tvMaLoai, tvTenLoai;

        public LoaiViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMaLoai = itemView.findViewById(R.id.tvMaLoai);
            tvTenLoai = itemView.findViewById(R.id.tvTenLoai);
        }
    }
}
