package com.example.fashionstoremanagerapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;

import com.example.fashionstoremanagerapp.model.HoaDon;
import com.example.fashionstoremanagerapp.model.KhachHang;
import com.example.fashionstoremanagerapp.model.NhanVien;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "FashionManagement.db";
    private static final int DATABASE_VERSION = 4; // Cập nhật phiên bản cơ sở dữ liệu

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tạo bảng Loai
        db.execSQL("CREATE TABLE Loai (" +
                "maLoai INTEGER PRIMARY KEY," +
                "tenLoai TEXT NOT NULL);");

        // Tạo bảng SanPham
        db.execSQL("CREATE TABLE SanPham (" +
                "maSanPham INTEGER PRIMARY KEY," +
                "tenSanPham TEXT NOT NULL," +
                "maLoai INTEGER," +
                "giaMua REAL NOT NULL," +
                "soLuong INTEGER NOT NULL," +
                "moTa TEXT," +
                "imageUri TEXT," +
                "FOREIGN KEY (maLoai) REFERENCES Loai(maLoai));");

        // Tạo bảng KhachHang
        db.execSQL(
                "CREATE TABLE KhachHang (" +
                        "maKhachHang INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "tenKhachHang TEXT NOT NULL, " +
                        "diaChi TEXT, " +
                        "soDienThoai TEXT, " +
                        "imageUri TEXT" +
                        ");"
        );


        // Tạo bảng NhanVien
        db.execSQL(
                "CREATE TABLE NhanVien (" +
                        "maNhanVien INTEGER PRIMARY KEY, " +
                        "tenNhanVien TEXT NOT NULL, " +
                        "soDienThoai TEXT, " +
                        "luong REAL, " +
                        "imageUri TEXT" +
                        ");"
        );


        // Tạo bảng TaiKhoan
        db.execSQL("CREATE TABLE TaiKhoan (" +
                "maTaiKhoan INTEGER PRIMARY KEY," +
                "tenDangNhap TEXT NOT NULL," +
                "matKhau TEXT NOT NULL," +
                "maNhanVien INTEGER," +
                "loaiTaiKhoan TEXT," +  // Thêm cột loaiTaiKhoan
                "FOREIGN KEY (maNhanVien) REFERENCES NhanVien(maNhanVien));");

        // Tạo bảng HoaDon
        db.execSQL("CREATE TABLE HoaDon (" +
                "maHoaDon INTEGER PRIMARY KEY," +
                "maKhachHang INTEGER," +
                "maNhanVien INTEGER," +
                "ngayMua TEXT NOT NULL," +
                "trangThai TEXT," +
                "gia REAL NOT NULL," +
                "FOREIGN KEY (maKhachHang) REFERENCES KhachHang(maKhachHang)," +
                "FOREIGN KEY (maNhanVien) REFERENCES NhanVien(maNhanVien));");


        // Tạo bảng HoaDonChiTiet
        db.execSQL("CREATE TABLE HoaDonChiTiet (" +
                "maHoaDon INTEGER," +
                "maSanPham INTEGER," +
                "gia REAL NOT NULL," +
                "soLuong INTEGER NOT NULL," +
                "PRIMARY KEY (maHoaDon, maSanPham)," +
                "FOREIGN KEY (maHoaDon) REFERENCES HoaDon(maHoaDon)," +
                "FOREIGN KEY (maSanPham) REFERENCES SanPham(maSanPham));");

        // Thêm dữ liệu mẫu
        insertSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            db.execSQL("DROP TABLE IF EXISTS Loai");
            db.execSQL("DROP TABLE IF EXISTS SanPham");
            db.execSQL("DROP TABLE IF EXISTS KhachHang");
            db.execSQL("DROP TABLE IF EXISTS NhanVien");
            db.execSQL("DROP TABLE IF EXISTS TaiKhoan");
            db.execSQL("DROP TABLE IF EXISTS HoaDon");
            db.execSQL("DROP TABLE IF EXISTS HoaDonChiTiet");
            onCreate(db); // Gọi lại phương thức onCreate để tạo lại bảng từ đầu
        }
    }



    private void insertSampleData(SQLiteDatabase db) {
        // Thêm dữ liệu mẫu vào bảng Loai
        db.execSQL("INSERT INTO Loai (maLoai, tenLoai) VALUES (1, 'Áo'), (2, 'Quần'), (3, 'Giày'), (4, 'Túi'), (5, 'Phụ kiện 1'), (6, 'Phụ kiện 2');");

        // Thêm dữ liệu mẫu vào bảng SanPham
        db.execSQL("INSERT INTO SanPham (maSanPham, tenSanPham, maLoai, giaMua, soLuong, moTa) VALUES " +
                "(1, 'Áo Thun', 1, 100000, 50, 'Áo thun chất lượng cao')," +
                "(2, 'Quần Jeans', 2, 200000, 30, 'Quần jeans thời trang')," +
                "(3, 'Giày Sneaker', 3, 300000, 20, 'Giày sneaker phong cách')," +
                "(4, 'Túi Xách', 4, 150000, 40, 'Túi xách tiện lợi')," +
                "(5, 'Mũ Lưỡi Trai', 5, 50000, 70, 'Mũ lưỡi trai năng động');");

        // Thêm dữ liệu mẫu vào bảng KhachHang
        db.execSQL("INSERT INTO KhachHang (maKhachHang, tenKhachHang, diaChi, soDienThoai) VALUES " +
                "(1, 'Nguyen Van A', '123 Đường A', '0123456789')," +
                "(2, 'Tran Thi B', '456 Đường B', '0987654321')," +
                "(3, 'Le Van C', '789 Đường C', '0123456790')," +
                "(4, 'Pham Thi D', '321 Đường D', '0987654322')," +
                "(5, 'Kim Thi D', '981 Đường D', '0987654322')," +
                "(6, 'Nguyen Van E', '654 Đường E', '0123456791');");

        // Thêm dữ liệu mẫu vào bảng NhanVien
        db.execSQL(
                "INSERT INTO NhanVien (maNhanVien, tenNhanVien, soDienThoai, luong, imageUri) VALUES " +
                        "(1, 'Nguyen Van K', '0123456781', 5000000, 'android.resource://com.example.fashionstoremanagerapp/drawable/profile'), " +
                        "(2, 'Tran Thi M', '0987654324', 6000000, 'android.resource://com.example.fashionstoremanagerapp/drawable/profile'), " +
                        "(3, 'Le Van N', '0123456782', 5500000, 'android.resource://com.example.fashionstoremanagerapp/drawable/profile'), " +
                        "(4, 'Pham Thi P', '0987654325', 5200000, 'android.resource://com.example.fashionstoremanagerapp/drawable/profile'), " +
                        "(5, 'Nguyen Van Q', '0987654325', 5800000, 'android.resource://com.example.fashionstoremanagerapp/drawable/profile'), " +
                        "(6, 'Nguyễn Duy Lâm', '0123456783', 5900000, 'android.resource://com.example.fashionstoremanagerapp/drawable/profile');"
        );



        // Thêm dữ liệu mẫu vào bảng TaiKhoan
        db.execSQL("INSERT INTO TaiKhoan (maTaiKhoan, tenDangNhap, matKhau, maNhanVien, loaiTaiKhoan) VALUES " +
                        "(1, 'nvk', '123456', 1, 'nhanvien'), " +
                        "(2, 'ttm', 'password', 2, 'nhanvien'), " +
                        "(3, 'lvn', 'password', 3, 'nhanvien'), " +
                        "(4, 'ptp', 'password', 4, 'nhanvien'), " +
                        "(5, 'nvq', 'password', 5, 'nhanvien'), " +
                        "(6, 'admin', '1', 6, 'admin');"
        );


        // Thêm dữ liệu mẫu vào bảng HoaDon
        db.execSQL("INSERT INTO HoaDon (maHoaDon, maKhachHang, maNhanVien, ngayMua, trangThai, gia) VALUES " +
                "(1, 1, 1, '2024-11-01', 'Đã thanh toán', 200000)," +
                "(2, 2, 2, '2024-11-02', 'Chưa thanh toán', 300000)," +
                "(3, 3, 3, '2024-11-03', 'Đã thanh toán', 150000)," +
                "(4, 4, 4, '2024-11-04', 'Chưa thanh toán', 50000)," +
                "(5, 5, 5, '2024-11-05', 'Đã thanh toán', 100000);");

        // Thêm dữ liệu mẫu vào bảng HoaDonChiTiet
        db.execSQL("INSERT INTO HoaDonChiTiet (maHoaDon, maSanPham, gia, soLuong) VALUES " +
                "(1, 1, 100000, 2)," +
                "(2, 2, 200000, 1)," +
                "(3, 3, 300000, 1)," +
                "(4, 4, 150000, 1)," +
                "(5, 5, 50000, 2);");
    }

    //------------------------------------------------------------------------------------------
}
