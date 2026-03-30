package com.example.fashionstoremanagerapp.model;

public class NhanVien {
    private int maNhanVien;
    private String tenNhanVien;
    private String soDienThoai;
    private double luong;
    private String imageUri;

    public NhanVien(int maNhanVien, String tenNhanVien, String soDienThoai, double luong, String imageUri) {
        this.maNhanVien = maNhanVien;
        this.tenNhanVien = tenNhanVien;
        this.soDienThoai = soDienThoai;
        this.luong = luong;
        this.imageUri = imageUri;
    }

    // Getter và Setter cho các thuộc tính
    public int getMaNhanVien() { return maNhanVien; }
    public String getTenNhanVien() { return tenNhanVien; }
    public String getSoDienThoai() { return soDienThoai; }
    public double getLuong() { return luong; }
    public String getImageUri() { return imageUri; }

    public void setMaNhanVien(int maNhanVien) { this.maNhanVien = maNhanVien; }
    public void setTenNhanVien(String tenNhanVien) { this.tenNhanVien = tenNhanVien; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public void setLuong(double luong) { this.luong = luong; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
}


