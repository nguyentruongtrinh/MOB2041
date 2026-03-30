package com.example.fashionstoremanagerapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.fashionstoremanagerapp.model.Loai;
import com.example.fashionstoremanagerapp.database.DBHelper;

import java.util.ArrayList;
import java.util.List;

public class LoaiDAO {
    private DBHelper dbHelper;

    public LoaiDAO(Context context) {
        dbHelper = new DBHelper(context);
    }

    // Lấy toàn bộ danh sách loại
    public List<Loai> getAllLoai() {
        List<Loai> loaiList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM Loai", null);
            if (cursor.moveToFirst()) {
                do {
                    int maLoai = cursor.getInt(cursor.getColumnIndexOrThrow("maLoai"));
                    String tenLoai = cursor.getString(cursor.getColumnIndexOrThrow("tenLoai"));
                    Loai loai = new Loai(maLoai, tenLoai);
                    loaiList.add(loai);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
        return loaiList;
    }

    // Thêm loại mới
    public void addLoai(Loai loai) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("maLoai", loai.getMaLoai());
            values.put("tenLoai", loai.getTenLoai());
            db.insert("Loai", null, values);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // Phương thức để lấy mã loại mới
    public int getNewMaLoai() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        int newMaLoai = 1;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT MAX(maLoai) FROM Loai", null);
            if (cursor.moveToFirst()) {
                newMaLoai = cursor.getInt(0) + 1;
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
        return newMaLoai;
    }

    // Cập nhật loại sản phẩm
    public void updateLoai(Loai loai) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("tenLoai", loai.getTenLoai());
            db.update("Loai", values, "maLoai = ?", new String[]{String.valueOf(loai.getMaLoai())});
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    // Xóa loại sản phẩm
    public void deleteLoai(int maLoai) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            db.delete("Loai", "maLoai = ?", new String[]{String.valueOf(maLoai)});
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }
}
