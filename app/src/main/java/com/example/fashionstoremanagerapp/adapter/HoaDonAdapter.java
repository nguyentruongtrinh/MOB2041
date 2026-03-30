package com.example.fashionstoremanagerapp.adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;


import com.example.fashionstoremanagerapp.model.HoaDon;
import com.example.fashionstoremanagerapp.R;

import java.util.List;

public class HoaDonAdapter extends RecyclerView.Adapter<HoaDonAdapter.HoaDonViewHolder> {

    private List<HoaDon> hoaDonList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(HoaDon hoaDon);
    }

    // Thêm interface để xử lý sự kiện vuốt
    public interface OnItemSwipeListener {
        void onItemSwipe(int position);
    }

    // Thêm biến listener trong adapter
    private OnItemSwipeListener swipeListener;


    // Thêm constructor nhận listener
    public HoaDonAdapter(List<HoaDon> hoaDonList, OnItemClickListener listener, OnItemSwipeListener swipeListener) {
        this.hoaDonList = hoaDonList;
        this.listener = listener;
        this.swipeListener = swipeListener;
    }

    // Thêm ItemTouchHelper.SimpleCallback để xử lý sự kiện vuốt
    public ItemTouchHelper.SimpleCallback getItemTouchHelperCallback() {
        return new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                swipeListener.onItemSwipe(position);
            }
        };
    }

    @NonNull
    @Override
    public HoaDonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hoa_don, parent, false);
        return new HoaDonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HoaDonViewHolder holder, int position) {
        HoaDon hoaDon = hoaDonList.get(position);
        holder.txtMaHoaDon.setText("ID: " + hoaDon.getMaHoaDon());
        holder.txtTenKhachHang.setText("Khách hàng: " + hoaDon.getTenKhachHang());
        holder.txtTenSanPham.setText("Sản phẩm: " + hoaDon.getTenSanPham());

        // Định dạng số tiền theo tiền Việt Nam
        String formattedGia = String.format("%,.0f", hoaDon.getGia()) + " VNĐ";
        holder.txtGia.setText("Tổng tiền: " + formattedGia);

        holder.txtNgayMua.setText("Ngày mua: " + hoaDon.getNgayMua());
        holder.txtTrangThai.setText("Trạng Thái: " + hoaDon.getTrangThai());
        holder.txtSoLuong.setText("Số lượng: " + hoaDon.getSoLuong()); // Hiển thị số lượng sản phẩm
        holder.bind(hoaDon, listener);

        Log.d("HoaDonAdapter", "HoaDon onBind: " + hoaDon.toString());
    }




    @Override
    public int getItemCount() {
        return hoaDonList.size();
    }

    public void updateList(List<HoaDon> newList) {
        hoaDonList = newList;
        Log.d("HoaDonAdapter", "Update list called. New list size: " + hoaDonList.size());
        notifyDataSetChanged();
    }

    public static class HoaDonViewHolder extends RecyclerView.ViewHolder {
        TextView txtMaHoaDon, txtTenKhachHang, txtTenSanPham, txtGia, txtNgayMua, txtTrangThai, txtSoLuong; // Thêm txtSoLuong

        public HoaDonViewHolder(@NonNull View itemView) {
            super(itemView);
            txtMaHoaDon = itemView.findViewById(R.id.txtMaHoaDon);
            txtTenKhachHang = itemView.findViewById(R.id.txtTenKhachHang);
            txtTenSanPham = itemView.findViewById(R.id.txtTenSanPham);
            txtGia = itemView.findViewById(R.id.txtGia);
            txtNgayMua = itemView.findViewById(R.id.txtNgayMua);
            txtTrangThai = itemView.findViewById(R.id.txtTrangThai);
            txtSoLuong = itemView.findViewById(R.id.txtSoLuong); // Thêm txtSoLuong
        }

        public void bind(final HoaDon hoaDon, final OnItemClickListener listener) {
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onItemClick(hoaDon);
                }
            });
        }
    }
}

