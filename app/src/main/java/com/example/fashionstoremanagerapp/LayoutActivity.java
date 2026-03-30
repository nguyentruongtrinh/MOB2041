package com.example.fashionstoremanagerapp;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.fashionstoremanagerapp.dao.TaiKhoanDAO;

public class LayoutActivity extends AppCompatActivity {
    ImageView imageView11;
    ImageView imageView16;
    ImageView imageView12;
    ImageView imageView14;
    ImageView imageView13;
    ImageView imageView15;
    ImageView imageVie2;
    ImageView imageVie1;
    ImageView imageView17;
    ImageView imageView18;
    ImageView imageVie3;
    private TextView textView2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_layout);

        imageView11 = findViewById(R.id.imageView11);
        imageView16 = findViewById(R.id.imageView16);
        imageView12 = findViewById(R.id.imageView12);
        imageView14 = findViewById(R.id.imageView14);
        imageView13 = findViewById(R.id.imageView13);
        imageView15 = findViewById(R.id.imageView15);
        imageView17 = findViewById(R.id.imageView17);
        imageView18 = findViewById(R.id.imageView18);
        imageVie2 = findViewById(R.id.imageVie2);
        imageVie1 = findViewById(R.id.imageVie1);
        imageVie3 = findViewById(R.id.imageVie3);
        textView2 = findViewById(R.id.textView2);

        // Lấy họ tên từ SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        String tenNhanVien = sharedPreferences.getString("tenNhanVien", "Người dùng");
        // Hiển thị họ tên trên TextView
        textView2.setText(tenNhanVien);

        imageView11.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LayoutActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        imageView16.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LayoutActivity.this, KhachHangActivity.class);
                startActivity(intent);
            }
        });

        imageView12.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LayoutActivity.this, NhanVienActivity.class);
                startActivity(intent);
            }
        });

        imageView14.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LayoutActivity.this, LoaiActivity.class);
                startActivity(intent);
            }
        });

        imageView13.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LayoutActivity.this, HoaDonActivity.class);
                startActivity(intent);
            }
        });

        imageView15.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LayoutActivity.this, TopProductsActivity.class);
                startActivity(intent);
            }
        });

        imageVie2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LayoutActivity.this, RevenueStatisticsActivity.class);
                startActivity(intent);
            }
        });

        imageVie1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LayoutActivity.this, TopProductsActivity.class);
                startActivity(intent);
            }
        });

        // Hiển thị Dialog khi bấm vào imageView17
        imageView17.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showChangePasswordDialog();
            }
        });

        imageView18.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LayoutActivity.this, IntroActivity.class);
                startActivity(intent);
            }
        });

        imageVie3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LayoutActivity.this, KhachHangActivity.class);
                startActivity(intent);
            }
        });

    }

    private void showChangePasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.RoundedDialog); // Sử dụng style RoundedDialog
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_change_password, null);
        builder.setView(dialogView);

        TextView textViewUsername = dialogView.findViewById(R.id.textViewUsername);
        EditText editTextOldPassword = dialogView.findViewById(R.id.editTextOldPassword);
        EditText editTextNewPassword = dialogView.findViewById(R.id.editTextNewPassword);
        EditText editTextConfirmPassword = dialogView.findViewById(R.id.editTextConfirmPassword);
        Button buttonChangePassword = dialogView.findViewById(R.id.buttonChangePassword);
        Button buttonCancel = dialogView.findViewById(R.id.buttonCancel);

        SharedPreferences sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        String username = sharedPreferences.getString("tenDangNhap", "");

        textViewUsername.setText("Tên đăng nhập: " + username);

        AlertDialog dialog = builder.create();

        // Thiết lập layout parameters để điều chỉnh kích thước của dialog
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                dialog.getWindow().setBackgroundDrawableResource(R.drawable.rounded_corner);
                dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
        });

        dialog.show();

        buttonCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        buttonChangePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String oldPassword = editTextOldPassword.getText().toString().trim();
                String newPassword = editTextNewPassword.getText().toString().trim();
                String confirmPassword = editTextConfirmPassword.getText().toString().trim();

                Log.d("ChangePassword", "Old Password: " + oldPassword);
                Log.d("ChangePassword", "Username: " + username);

                if (validateInputs(oldPassword, newPassword, confirmPassword)) {
                    TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO(LayoutActivity.this);
                    if (taiKhoanDAO.checkOldPassword(username, oldPassword)) {
                        Log.d("ChangePassword", "Old Password Matched");
                        if (newPassword.equals(confirmPassword)) {
                            if (taiKhoanDAO.updatePassword(username, newPassword)) {
                                Toast.makeText(LayoutActivity.this, "Đổi mật khẩu thành công", Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                            } else {
                                Toast.makeText(LayoutActivity.this, "Đổi mật khẩu thất bại", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(LayoutActivity.this, "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.d("ChangePassword", "Old Password Mismatch");
                        Toast.makeText(LayoutActivity.this, "Mật khẩu cũ không đúng", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private boolean validateInputs(String oldPassword, String newPassword, String confirmPassword) {
        if (oldPassword.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mật khẩu cũ", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (newPassword.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mật khẩu mới", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (confirmPassword.isEmpty()) {
            Toast.makeText(this, "Vui lòng xác nhận mật khẩu mới", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (newPassword.length() < 6) {
            Toast.makeText(this, "Mật khẩu mới phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

}
