package com.example.fashionstoremanagerapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.fashionstoremanagerapp.model.Product;
import com.example.fashionstoremanagerapp.database.DBHelper;

import java.util.ArrayList;
import java.util.List;

public class SanPhamDAO {
    private DBHelper dbHelper;
    private SQLiteDatabase db;

    public SanPhamDAO(Context context) {
        dbHelper = new DBHelper(context);
    }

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

    // Phương thức để thêm sản phẩm vào cơ sở dữ liệu
    public void insertProduct(String name, String category, String price, int quantity, String description, String imageUri) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("tenSanPham", name);
        contentValues.put("giaMua", Double.parseDouble(price));
        contentValues.put("soLuong", quantity);
        contentValues.put("moTa", description);
        contentValues.put("imageUri", imageUri);

        // Giả sử bạn có bảng Loai để tìm maLoai từ tên loại
        Cursor cursor = db.rawQuery("SELECT maLoai FROM Loai WHERE tenLoai = ?", new String[]{category});
        if (cursor.moveToFirst()) {
            int maLoai = cursor.getInt(0);
            contentValues.put("maLoai", maLoai);
        }
        cursor.close();

        db.insert("SanPham", null, contentValues);
        db.close();
    }

    // Phương thức cập nhật sản phẩm
    public void updateProduct(int id, String name, String category, String price, int quantity, String description, String imageUri) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("tenSanPham", name);
        contentValues.put("giaMua", Double.parseDouble(price));
        contentValues.put("soLuong", quantity);
        contentValues.put("moTa", description);
        contentValues.put("imageUri", imageUri);

        // Giả sử bạn có bảng Loai để tìm maLoai từ tên loại
        Cursor cursor = db.rawQuery("SELECT maLoai FROM Loai WHERE tenLoai = ?", new String[]{category});
        if (cursor.moveToFirst()) {
            int maLoai = cursor.getInt(0);
            contentValues.put("maLoai", maLoai);
        }
        cursor.close();

        db.update("SanPham", contentValues, "maSanPham = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Xóa sản phẩm
    public void deleteProduct(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("SanPham", "maSanPham = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Lấy toàn bộ danh sách sản phẩm
    public List<Product> getAllSanPham() {
        List<Product> sanPhamList = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM SanPham", null);
            if (cursor.moveToFirst()) {
                int maSanPhamIndex = cursor.getColumnIndex("maSanPham");
                int tenSanPhamIndex = cursor.getColumnIndex("tenSanPham");
                int giaMuaIndex = cursor.getColumnIndex("giaMua");
                int soLuongIndex = cursor.getColumnIndex("soLuong");
                int moTaIndex = cursor.getColumnIndex("moTa");
                int imageUriIndex = cursor.getColumnIndex("imageUri");
                int maLoaiIndex = cursor.getColumnIndex("maLoai");

                do {
                    int maSanPham = cursor.getInt(maSanPhamIndex);
                    String tenSanPham = cursor.getString(tenSanPhamIndex);
                    double giaMua = cursor.getDouble(giaMuaIndex);
                    int soLuong = cursor.getInt(soLuongIndex);
                    String moTa = cursor.getString(moTaIndex);
                    String imageUri = cursor.getString(imageUriIndex);
                    int maLoai = cursor.getInt(maLoaiIndex);

                    String categoryName = getCategoryName(maLoai);
                    Product sanPham = new Product(maSanPham, tenSanPham, categoryName, giaMua, soLuong, moTa, imageUri);
                    sanPhamList.add(sanPham);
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
        return sanPhamList;
    }

    private String getCategoryName(int maLoai) {
        String categoryName = "";
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT tenLoai FROM Loai WHERE maLoai = ?", new String[]{String.valueOf(maLoai)});
        if (cursor.moveToFirst()) {
            categoryName = cursor.getString(0);
        }
        cursor.close();
        return categoryName;
    }

    //----------------------------------------------------------------------------------

    // Top 5 Sản Phẩm
    public List<Product> getTop5Products() {
        List<Product> topProducts = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        try {
            String query = "SELECT sp.maSanPham, sp.tenSanPham, sp.imageUri, sp.moTa, lo.tenLoai, SUM(hdct.soLuong) as totalQuantity, SUM(hdct.gia * hdct.soLuong) as totalRevenue " +
                    "FROM SanPham sp " +
                    "JOIN HoaDonChiTiet hdct ON sp.maSanPham = hdct.maSanPham " +
                    "JOIN Loai lo ON sp.maLoai = lo.maLoai " +
                    "GROUP BY sp.maSanPham, sp.tenSanPham, sp.imageUri, sp.moTa, lo.tenLoai " +
                    "ORDER BY totalQuantity DESC " +
                    "LIMIT 5";
            cursor = db.rawQuery(query, null);
            if (cursor.moveToFirst()) {
                // Xác định các cột theo tên đã cung cấp
                int maSanPhamIndex = cursor.getColumnIndex("maSanPham");
                int tenSanPhamIndex = cursor.getColumnIndex("tenSanPham");
                int imageUriIndex = cursor.getColumnIndex("imageUri");
                int moTaIndex = cursor.getColumnIndex("moTa");
                int tenLoaiIndex = cursor.getColumnIndex("tenLoai");
                int totalQuantityIndex = cursor.getColumnIndex("totalQuantity");
                int totalRevenueIndex = cursor.getColumnIndex("totalRevenue");

                if (maSanPhamIndex == -1 || tenSanPhamIndex == -1 || imageUriIndex == -1 ||
                        moTaIndex == -1 || tenLoaiIndex == -1 || totalQuantityIndex == -1 || totalRevenueIndex == -1) {
                    throw new SQLException("Column not found in the database.");
                }

                do {
                    int maSanPham = cursor.getInt(maSanPhamIndex);
                    String tenSanPham = cursor.getString(tenSanPhamIndex);
                    String imageUri = cursor.getString(imageUriIndex);
                    String moTa = cursor.getString(moTaIndex);
                    String tenLoai = cursor.getString(tenLoaiIndex);
                    int totalQuantity = cursor.getInt(totalQuantityIndex);
                    double totalRevenue = cursor.getDouble(totalRevenueIndex);

                    Product product = new Product(maSanPham, tenSanPham, tenLoai, totalRevenue, totalQuantity, moTa, imageUri);
                    topProducts.add(product);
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
        return topProducts;
    }

}
