package com.example.fashionstoremanagerapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

import com.example.fashionstoremanagerapp.model.KhachHang;
import com.example.fashionstoremanagerapp.database.DBHelper;

import java.util.ArrayList;
import java.util.List;

public class KhachHangDAO {
    private DBHelper dbHelper;

    public KhachHangDAO(Context context) {
        dbHelper = new DBHelper(context);
    }

    // Lấy toàn bộ danh sách khách hàng
    public List<KhachHang> getAllKhachHang() {
        List<KhachHang> khachHangList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM KhachHang", null);
            if (cursor.moveToFirst()) {
                int maKhachHangIndex = cursor.getColumnIndex("maKhachHang");
                int tenKhachHangIndex = cursor.getColumnIndex("tenKhachHang");
                int diaChiIndex = cursor.getColumnIndex("diaChi");
                int soDienThoaiIndex = cursor.getColumnIndex("soDienThoai");
                int imageUriIndex = cursor.getColumnIndex("imageUri");

                do {
                    int maKhachHang = cursor.getInt(maKhachHangIndex);
                    String tenKhachHang = cursor.getString(tenKhachHangIndex);
                    String diaChi = cursor.getString(diaChiIndex);
                    String soDienThoai = cursor.getString(soDienThoaiIndex);
                    String imageUri = cursor.getString(imageUriIndex);

                    KhachHang khachHang = new KhachHang(maKhachHang, tenKhachHang, diaChi, soDienThoai, imageUri);
                    khachHangList.add(khachHang);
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
        return khachHangList;
    }

    // Thêm khách hàng mới
    public void insertKhachHang(KhachHang khachHang) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            contentValues.put("tenKhachHang", khachHang.getTenKhachHang());
            contentValues.put("diaChi", khachHang.getDiaChi());
            contentValues.put("soDienThoai", khachHang.getSoDienThoai());
            contentValues.put("imageUri", khachHang.getImageUri());
            db.insert("KhachHang", null, contentValues);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // Cập nhật khách hàng
    public void updateKhachHang(KhachHang khachHang) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues contentValues = new ContentValues();
            contentValues.put("tenKhachHang", khachHang.getTenKhachHang());
            contentValues.put("diaChi", khachHang.getDiaChi());
            contentValues.put("soDienThoai", khachHang.getSoDienThoai());
            contentValues.put("imageUri", khachHang.getImageUri());
            db.update("KhachHang", contentValues, "maKhachHang = ?", new String[]{String.valueOf(khachHang.getMaKhachHang())});
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // Xóa khách hàng
    public void deleteKhachHang(int maKhachHang) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.delete("KhachHang", "maKhachHang = ?", new String[]{String.valueOf(maKhachHang)});
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }
}
