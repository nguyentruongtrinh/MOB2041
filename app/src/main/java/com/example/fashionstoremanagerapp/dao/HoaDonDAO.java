package com.example.fashionstoremanagerapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.fashionstoremanagerapp.model.HoaDon;
import com.example.fashionstoremanagerapp.database.DBHelper;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HoaDonDAO {
    private DBHelper dbHelper;
    private SQLiteDatabase db;

    private SQLiteDatabase getWritableDatabase() {
        if (db == null || !db.isOpen()) {
            db = dbHelper.getWritableDatabase();
        }
        return db;
    }

    private SQLiteDatabase getReadableDatabase() {
        if (db == null || !db.isOpen()) {
            db = dbHelper.getReadableDatabase();
        }
        return db;
    }

    public HoaDonDAO(Context context) {
        dbHelper = new DBHelper(context);
    }

    // Chức năng quản lý hoá đơn
    // Lấy toàn bộ danh sách hóa đơn
    public List<HoaDon> getAllHoaDon() {
        List<HoaDon> hoaDonList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            String query = "SELECT HoaDon.maHoaDon, KhachHang.tenKhachHang, NhanVien.tenNhanVien, SanPham.tenSanPham, HoaDon.gia, HoaDon.ngayMua, HoaDon.trangThai, HoaDonChiTiet.soLuong " +
                    "FROM HoaDon " +
                    "JOIN KhachHang ON HoaDon.maKhachHang = KhachHang.maKhachHang " +
                    "JOIN HoaDonChiTiet ON HoaDon.maHoaDon = HoaDonChiTiet.maHoaDon " +
                    "JOIN SanPham ON HoaDonChiTiet.maSanPham = SanPham.maSanPham " +
                    "JOIN NhanVien ON HoaDon.maNhanVien = NhanVien.maNhanVien";
            cursor = db.rawQuery(query, null);
            if (cursor.moveToFirst()) {
                do {
                    int maHoaDon = cursor.getInt(0);
                    String tenKhachHang = cursor.getString(1);
                    String tenNhanVien = cursor.getString(2);
                    String tenSanPham = cursor.getString(3);
                    double gia = cursor.getDouble(4);
                    String ngayMua = cursor.getString(5);
                    String trangThai = cursor.getString(6);
                    int soLuong = cursor.getInt(7);

                    HoaDon hoaDon = new HoaDon(maHoaDon, tenKhachHang, tenNhanVien, tenSanPham, gia, ngayMua, trangThai, soLuong);
                    hoaDonList.add(hoaDon);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return hoaDonList;
    }

    // Lấy danh sách tên khách hàng
    public List<String> getKhachHangNames() {
        List<String> khachHangNames = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT tenKhachHang FROM KhachHang", null);
            if (cursor.moveToFirst()) {
                do {
                    khachHangNames.add(cursor.getString(0));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return khachHangNames;
    }

    // Lấy danh sách tên nhân viên
    public List<String> getNhanVienNames() {
        List<String> nhanVienNames = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT tenNhanVien FROM NhanVien", null);
            if (cursor.moveToFirst()) {
                do {
                    nhanVienNames.add(cursor.getString(0));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return nhanVienNames;
    }

    // Lấy danh sách tên sản phẩm
    public List<String> getSanPhamNames() {
        List<String> sanPhamNames = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT tenSanPham FROM SanPham", null);
            if (cursor.moveToFirst()) {
                do {
                    sanPhamNames.add(cursor.getString(0));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return sanPhamNames;
    }

    // Lấy giá sản phẩm dựa trên tên sản phẩm
    public double getGiaSanPham(String tenSanPham) {
        double gia = 0.0;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT giaMua FROM SanPham WHERE tenSanPham = ?", new String[]{tenSanPham});
            if (cursor.moveToFirst()) {
                gia = cursor.getDouble(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return gia;
    }

    // Thêm hóa đơn mới
    public void addHoaDon(String tenKhachHang, String tenNhanVien, String tenSanPham, String ngayMua, boolean trangThai, double gia, int soLuong) {
        SQLiteDatabase db = null;
        Cursor cursorKH = null, cursorNV = null, cursorSP = null;
        try {
            db = dbHelper.getWritableDatabase();
            Log.d("HoaDonDAO", "Database opened for writing");

            // Chuyển đổi định dạng ngày
            SimpleDateFormat inputFormat = new SimpleDateFormat("d/MM/yyyy", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String formattedDate = outputFormat.format(inputFormat.parse(ngayMua));

            // Lấy mã khách hàng
            cursorKH = db.rawQuery("SELECT maKhachHang FROM KhachHang WHERE tenKhachHang = ?", new String[]{tenKhachHang});
            if (cursorKH.moveToFirst()) {
                int maKhachHang = cursorKH.getInt(0);
                Log.d("HoaDonDAO", "maKhachHang: " + maKhachHang);

                // Lấy mã nhân viên
                cursorNV = db.rawQuery("SELECT maNhanVien FROM NhanVien WHERE tenNhanVien = ?", new String[]{tenNhanVien});
                if (cursorNV.moveToFirst()) {
                    int maNhanVien = cursorNV.getInt(0);
                    Log.d("HoaDonDAO", "maNhanVien: " + maNhanVien);

                    // Lấy mã sản phẩm
                    cursorSP = db.rawQuery("SELECT maSanPham FROM SanPham WHERE tenSanPham = ?", new String[]{tenSanPham});
                    if (cursorSP.moveToFirst()) {
                        int maSanPham = cursorSP.getInt(0);
                        Log.d("HoaDonDAO", "maSanPham: " + maSanPham);

                        // Thêm hóa đơn vào bảng HoaDon
                        ContentValues hoaDonValues = new ContentValues();
                        hoaDonValues.put("maKhachHang", maKhachHang);
                        hoaDonValues.put("maNhanVien", maNhanVien);
                        hoaDonValues.put("ngayMua", formattedDate);
                        hoaDonValues.put("trangThai", trangThai ? "Đã thanh toán" : "Chưa thanh toán");
                        hoaDonValues.put("gia", gia * soLuong); // Tổng giá dựa trên số lượng
                        long maHoaDon = db.insert("HoaDon", null, hoaDonValues);
                        Log.d("HoaDonDAO", "Inserted HoaDon: " + maHoaDon);

                        // Thêm chi tiết hóa đơn vào bảng HoaDonChiTiet
                        ContentValues chiTietValues = new ContentValues();
                        chiTietValues.put("maHoaDon", maHoaDon);
                        chiTietValues.put("maSanPham", maSanPham);
                        chiTietValues.put("gia", gia);
                        chiTietValues.put("soLuong", soLuong); // Thêm số lượng sản phẩm
                        long rowId = db.insert("HoaDonChiTiet", null, chiTietValues);
                        Log.d("HoaDonDAO", "Inserted HoaDonChiTiet: " + rowId);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("HoaDonDAO", "Error adding HoaDon", e);
        } finally {
            if (cursorKH != null) {
                cursorKH.close();
            }
            if (cursorNV != null) {
                cursorNV.close();
            }
            if (cursorSP != null) {
                cursorSP.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
                Log.d("HoaDonDAO", "Database closed");
            }
        }
    }




    // Cập nhật hóa đơn hiện tại
    public void updateHoaDon(HoaDon hoaDon) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.beginTransaction(); // Bắt đầu transaction

            ContentValues hoaDonValues = new ContentValues();
            hoaDonValues.put("maKhachHang", getKhachHangId(hoaDon.getTenKhachHang(), db));
            hoaDonValues.put("maNhanVien", getNhanVienId(hoaDon.getTenNhanVien(), db));
            hoaDonValues.put("ngayMua", hoaDon.getNgayMua());
            hoaDonValues.put("trangThai", hoaDon.getTrangThai());
            hoaDonValues.put("gia", hoaDon.getGia() * hoaDon.getSoLuong());

            int rowsUpdated = db.update("HoaDon", hoaDonValues, "maHoaDon = ?", new String[]{String.valueOf(hoaDon.getMaHoaDon())});
            if (rowsUpdated == 0) {
                throw new SQLException("Failed to update HoaDon");
            }

            ContentValues chiTietValues = new ContentValues();
            chiTietValues.put("maSanPham", getSanPhamId(hoaDon.getTenSanPham(), db));
            chiTietValues.put("gia", hoaDon.getGia());
            chiTietValues.put("soLuong", hoaDon.getSoLuong());

            rowsUpdated = db.update("HoaDonChiTiet", chiTietValues, "maHoaDon = ?", new String[]{String.valueOf(hoaDon.getMaHoaDon())});
            if (rowsUpdated == 0) {
                throw new SQLException("Failed to update HoaDonChiTiet");
            }

            db.setTransactionSuccessful(); // Đánh dấu transaction thành công
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.endTransaction(); // Kết thúc transaction
                if (db.isOpen()) {
                    db.close();
                }
            }
        }
    }

    // Xóa hóa đơn
    public void deleteHoaDon(int maHoaDon) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.delete("HoaDon", "maHoaDon = ?", new String[]{String.valueOf(maHoaDon)});
            db.delete("HoaDonChiTiet", "maHoaDon = ?", new String[]{String.valueOf(maHoaDon)});
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // Phương thức để lấy mã khách hàng từ tên khách hàng
    private int getKhachHangId(String tenKhachHang, SQLiteDatabase db) {
        Cursor cursor = null;
        int id = -1;
        try {
            cursor = db.rawQuery("SELECT maKhachHang FROM KhachHang WHERE tenKhachHang = ?", new String[]{tenKhachHang});
            if (cursor.moveToFirst()) {
                id = cursor.getInt(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return id;
    }


    // Phương thức để lấy mã nhân viên từ tên nhân viên
    private int getNhanVienId(String tenNhanVien, SQLiteDatabase db) {
        Cursor cursor = null;
        int id = -1;
        try {
            cursor = db.rawQuery("SELECT maNhanVien FROM NhanVien WHERE tenNhanVien = ?", new String[]{tenNhanVien});
            if (cursor.moveToFirst()) {
                id = cursor.getInt(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return id;
    }


    // Phương thức để lấy mã sản phẩm từ tên sản phẩm
    private int getSanPhamId(String tenSanPham, SQLiteDatabase db) {
        Cursor cursor = null;
        int id = -1;
        try {
            cursor = db.rawQuery("SELECT maSanPham FROM SanPham WHERE tenSanPham = ?", new String[]{tenSanPham});
            if (cursor.moveToFirst()) {
                id = cursor.getInt(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return id;
    }

    //---------------------------------------------------------------------------------------

    public List<Entry> getRevenueData(String start, String end) {
        List<Entry> revenueData = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        try {
            String query = "SELECT ngayMua, SUM(gia) as totalRevenue " +
                    "FROM HoaDon " +
                    "WHERE trangThai = 'Đã thanh toán' AND ngayMua BETWEEN ? AND ? " +
                    "GROUP BY ngayMua " +
                    "ORDER BY ngayMua";
            cursor = db.rawQuery(query, new String[]{start, end});
            if (cursor.moveToFirst()) {
                int ngayMuaIndex = cursor.getColumnIndex("ngayMua");
                int totalRevenueIndex = cursor.getColumnIndex("totalRevenue");

                do {
                    String date = cursor.getString(ngayMuaIndex);
                    float totalRevenue = cursor.getFloat(totalRevenueIndex);
                    revenueData.add(new Entry(Float.parseFloat(date.replaceAll("-", "")), totalRevenue));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return revenueData;
    }

}

