package com.example.fashionstoremanagerapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.fashionstoremanagerapp.database.DBHelper;

public class TaiKhoanDAO {
    private DBHelper dbHelper;

    public TaiKhoanDAO(Context context) {
        dbHelper = new DBHelper(context);
    }

    public boolean checkOldPassword(String username, String oldPassword) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("TaiKhoan", new String[]{"matKhau"}, "tenDangNhap=?",
                new String[]{username}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            // Ghi log các tên cột có trong Cursor
            for (String columnName : cursor.getColumnNames()) {
                Log.d("ColumnName", columnName);
            }
            // Lấy giá trị cột "matKhau"
            int columnIndex = cursor.getColumnIndex("matKhau");
            if (columnIndex != -1) {
                String storedPassword = cursor.getString(columnIndex);
                cursor.close();
                db.close();
                return storedPassword.equals(oldPassword);
            } else {
                cursor.close();
                db.close();
                return false;
            }
        } else {
            if (cursor != null) cursor.close();
            db.close();
            return false;
        }
    }



    public boolean updatePassword(String username, String newPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("matKhau", newPassword);
        int rows = db.update("TaiKhoan", values, "tenDangNhap=?", new String[]{username});
        db.close();
        return rows > 0;
    }
}
