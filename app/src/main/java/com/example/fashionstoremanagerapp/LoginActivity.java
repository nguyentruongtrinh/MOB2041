package com.example.fashionstoremanagerapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fashionstoremanagerapp.database.DBHelper;

public class LoginActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private EditText edtUsername, edtPassword;
    private CheckBox chkRememberMe;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DBHelper(this);
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        chkRememberMe = findViewById(R.id.chkRememberMe);
        btnLogin = findViewById(R.id.btnLogin);

        loadLoginInfo();

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = edtUsername.getText().toString();
                String password = edtPassword.getText().toString();
                if (checkLogin(username, password)) {
                    // Lưu thông tin đăng nhập nếu checkbox nhớ mật khẩu được tick
                    if (chkRememberMe.isChecked()) {
                        saveLoginInfo(username, password);
                    } else {
                        clearLoginInfo();
                    }
                    // Đăng nhập thành công, chuyển đến màn hình chính
                    Intent intent = new Intent(LoginActivity.this, LayoutActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    // Đăng nhập thất bại
                    Toast.makeText(LoginActivity.this, "Tên đăng nhập hoặc mật khẩu không chính xác!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private boolean checkLogin(String username, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM TaiKhoan WHERE tenDangNhap =? AND matKhau =?", new String[]{username, password});
        if (cursor.moveToFirst()) {
            // Lấy thông tin maNhanVien từ bảng TaiKhoan
            int maNhanVienIndex = cursor.getColumnIndex("maNhanVien");
            if (maNhanVienIndex >= 0) {
                int maNhanVien = cursor.getInt(maNhanVienIndex);
                // Lấy thông tin tenNhanVien từ bảng NhanVien dựa trên maNhanVien
                Cursor nvCursor = db.rawQuery("SELECT tenNhanVien FROM NhanVien WHERE maNhanVien = ?", new String[]{String.valueOf(maNhanVien)});
                if (nvCursor.moveToFirst()) {
                    int tenNhanVienIndex = nvCursor.getColumnIndex("tenNhanVien");
                    if (tenNhanVienIndex >= 0) {
                        String tenNhanVien = nvCursor.getString(tenNhanVienIndex);
                        // Lưu họ tên vào SharedPreferences
                        SharedPreferences sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("tenNhanVien", tenNhanVien);
                        editor.putString("tenDangNhap", username); // Lưu tên đăng nhập
                        editor.apply();
                    }
                }
                nvCursor.close();
            }
            cursor.close();
            return true;
        } else {
            cursor.close();
            return false;
        }
    }


    private void saveLoginInfo(String username, String password) {
        SharedPreferences sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("username", username);
        editor.putString("password", password);
        editor.apply();
    }

    private void clearLoginInfo() {
        SharedPreferences sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }

    private void loadLoginInfo() {
        SharedPreferences sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        String username = sharedPreferences.getString("username", "");
        String password = sharedPreferences.getString("password", "");
        edtUsername.setText(username);
        edtPassword.setText(password);
        chkRememberMe.setChecked(!username.isEmpty() && !password.isEmpty());
    }
}
