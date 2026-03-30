package com.example.fashionstoremanagerapp.model;

public class HoaDon {
    private int maHoaDon;
    private String tenKhachHang;
    private String tenNhanVien;  // Thêm thuộc tính này
    private String tenSanPham;
    private double gia;
    private String ngayMua;
    private String trangThai;
    private int soLuong;

    public HoaDon(int maHoaDon, String tenKhachHang, String tenNhanVien, String tenSanPham, double gia, String ngayMua, String trangThai, int soLuong) {
        this.maHoaDon = maHoaDon;
        this.tenKhachHang = tenKhachHang;
        this.tenNhanVien = tenNhanVien;  // Thêm thuộc tính này
        this.tenSanPham = tenSanPham;
        this.gia = gia;
        this.ngayMua = ngayMua;
        this.trangThai = trangThai;
        this.soLuong = soLuong;
    }

    public int getMaHoaDon() {
        return maHoaDon;
    }

    public String getTenKhachHang() {
        return tenKhachHang;
    }

    public String getTenNhanVien() {  // Thêm getter cho tenNhanVien
        return tenNhanVien;
    }

    public String getTenSanPham() {
        return tenSanPham;
    }

    public double getGia() {
        return gia;
    }

    public String getNgayMua() {
        return ngayMua;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setMaHoaDon(int maHoaDon) {
        this.maHoaDon = maHoaDon;
    }

    public void setTenKhachHang(String tenKhachHang) {
        this.tenKhachHang = tenKhachHang;
    }

    public void setTenNhanVien(String tenNhanVien) {  // Thêm setter cho tenNhanVien
        this.tenNhanVien = tenNhanVien;
    }

    public void setTenSanPham(String tenSanPham) {
        this.tenSanPham = tenSanPham;
    }

    public void setGia(double gia) {
        this.gia = gia;
    }

    public void setNgayMua(String ngayMua) {
        this.ngayMua = ngayMua;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }
}
