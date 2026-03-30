package com.example.fashionstoremanagerapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;

import com.example.fashionstoremanagerapp.model.NhanVien;
import com.example.fashionstoremanagerapp.database.DBHelper;

import java.util.ArrayList;
import java.util.List;

public class NhanVienDAO {
    private DBHelper dbHelper;

    public NhanVienDAO(Context context) {
        dbHelper = new DBHelper(context);
    }

    // Lấy toàn bộ danh sách nhân viên
    public List<NhanVien> getAllNhanVien() {
        List<NhanVien> nhanVienList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM NhanVien", null);
            if (cursor.moveToFirst()) {
                int maNhanVienIndex = cursor.getColumnIndexOrThrow("maNhanVien");
                int tenNhanVienIndex = cursor.getColumnIndexOrThrow("tenNhanVien");
                int soDienThoaiIndex = cursor.getColumnIndexOrThrow("soDienThoai");
                int luongIndex = cursor.getColumnIndexOrThrow("luong");
                int imageUriIndex = cursor.getColumnIndexOrThrow("imageUri");

                do {
                    int maNhanVien = cursor.getInt(maNhanVienIndex);
                    String tenNhanVien = cursor.getString(tenNhanVienIndex);
                    String soDienThoai = cursor.getString(soDienThoaiIndex);
                    double luong = cursor.getDouble(luongIndex);
                    String imageUri = cursor.getString(imageUriIndex);

                    NhanVien nhanVien = new NhanVien(maNhanVien, tenNhanVien, soDienThoai, luong, imageUri);
                    nhanVienList.add(nhanVien);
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
        return nhanVienList;
    }

    // Thêm nhân viên mới
    public void addNhanVien(NhanVien nhanVien) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("maNhanVien", nhanVien.getMaNhanVien());
            values.put("tenNhanVien", nhanVien.getTenNhanVien());
            values.put("soDienThoai", nhanVien.getSoDienThoai());
            values.put("luong", nhanVien.getLuong());
            values.put("imageUri", nhanVien.getImageUri());
            db.insert("NhanVien", null, values);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // Cập nhật nhân viên
    public void updateNhanVien(NhanVien nhanVien) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("tenNhanVien", nhanVien.getTenNhanVien());
            values.put("soDienThoai", nhanVien.getSoDienThoai());
            values.put("luong", nhanVien.getLuong());
            values.put("imageUri", nhanVien.getImageUri());
            db.update("NhanVien", values, "maNhanVien = ?", new String[]{String.valueOf(nhanVien.getMaNhanVien())});
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // Phương thức để lấy mã nhân viên mới
    public int getNewMaNhanVien() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        int newMaNhanVien = 1;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT MAX(maNhanVien) FROM NhanVien", null);
            if (cursor.moveToFirst()) {
                newMaNhanVien = cursor.getInt(0) + 1;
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
        return newMaNhanVien;
    }

    // Xóa nhân viên
    public void deleteNhanVien(int maNhanVien) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.delete("NhanVien", "maNhanVien = ?", new String[]{String.valueOf(maNhanVien)});
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }
}
