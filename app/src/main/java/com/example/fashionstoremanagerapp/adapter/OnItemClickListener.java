package com.example.fashionstoremanagerapp.adapter;

import com.example.fashionstoremanagerapp.model.KhachHang;

public interface OnItemClickListener {
    void onItemClick(KhachHang khachHang);
    void onDeleteClick(KhachHang khachHang, int position);
}

