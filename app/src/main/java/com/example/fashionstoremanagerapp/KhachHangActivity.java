package com.example.fashionstoremanagerapp;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.Manifest;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fashionstoremanagerapp.adapter.KhachHangAdapter;
import com.example.fashionstoremanagerapp.adapter.OnItemClickListener;
import com.example.fashionstoremanagerapp.dao.KhachHangDAO;
import com.example.fashionstoremanagerapp.database.DBHelper;
import com.example.fashionstoremanagerapp.model.KhachHang;

import java.util.ArrayList;
import java.util.List;

public class KhachHangActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private RecyclerView recyclerViewKhachHang;
    private KhachHangDAO khachHangDAO;
    private EditText etSearch;
    private ImageView ivSearch;
    private ImageView dialogIvKhachHang;

    private com.google.android.material.floatingactionbutton.FloatingActionButton fabAddKhachHang;
    private KhachHangAdapter khachHangAdapter;
    private DBHelper dbHelper;
    private List<KhachHang> khachHangList;
    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_khachhang);

        // Yêu cầu quyền truy cập thư viện ảnh
        checkAndRequestPermissions();

        recyclerViewKhachHang = findViewById(R.id.recyclerViewKhachHang);
        etSearch = findViewById(R.id.etSearch);
        ivSearch = findViewById(R.id.ivSearch);
        fabAddKhachHang = findViewById(R.id.fabAddKhachHang);
        dbHelper = new DBHelper(this);

        khachHangDAO = new KhachHangDAO(this);

        // Lấy danh sách khách hàng từ cơ sở dữ liệu
        khachHangList = khachHangDAO.getAllKhachHang();

        // Thiết lập LayoutManager cho RecyclerView
        recyclerViewKhachHang.setLayoutManager(new LinearLayoutManager(this));

        // Tạo adapter và gán cho RecyclerView
        khachHangAdapter = new KhachHangAdapter(this, khachHangList, new OnItemClickListener() {
            @Override
            public void onItemClick(KhachHang khachHang) {
                showEditKhachHangDialog(khachHang);
            }

            @Override
            public void onDeleteClick(KhachHang khachHang, int position) {
                showDeleteConfirmationDialog(khachHang, position);
            }
        });
        recyclerViewKhachHang.setAdapter(khachHangAdapter);

        // Xử lý sự kiện bấm vào ImageView để tìm kiếm
        ivSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String keyword = etSearch.getText().toString();
                filterKhachHang(keyword);
            }
        });

        // Xử lý sự kiện bấm vào FloatingActionButton để thêm khách hàng mới
        fabAddKhachHang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddKhachHangDialog();
            }
        });
    }


    private static final int REQUEST_CODE_READ_EXTERNAL_STORAGE = 2;

    private void checkAndRequestPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_CODE_READ_EXTERNAL_STORAGE);
        }
    }

    private void filterKhachHang(String keyword) {
        List<KhachHang> filteredList = new ArrayList<>();
        for (KhachHang kh : khachHangList) {
            if (kh.getTenKhachHang().toLowerCase().contains(keyword.toLowerCase()) ||
                    kh.getDiaChi().toLowerCase().contains(keyword.toLowerCase()) ||
                    kh.getSoDienThoai().toLowerCase().contains(keyword.toLowerCase())) {
                filteredList.add(kh);
            }
        }
        khachHangAdapter.updateList(filteredList);
    }

    private void showAddKhachHangDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        // Custom tiêu đề chỉnh sửa khách hàng
        View customTitleView = LayoutInflater.from(this).inflate(R.layout.title_addcustomer, null);
        builder.setCustomTitle(customTitleView);

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_khachhang, null);
        builder.setView(view);

        dialogIvKhachHang = view.findViewById(R.id.ivKhachHang);  // Khởi tạo biến
        final EditText etTenKhachHang = view.findViewById(R.id.etTenKhachHang);
        final EditText etDiaChi = view.findViewById(R.id.etDiaChi);
        final EditText etSoDienThoai = view.findViewById(R.id.etSoDienThoai);

        dialogIvKhachHang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImageChooser();
            }
        });

        builder.setPositiveButton("Thêm", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String tenKhachHang = etTenKhachHang.getText().toString();
                String diaChi = etDiaChi.getText().toString();
                String soDienThoai = etSoDienThoai.getText().toString();
                String imageUri = selectedImageUri != null ? selectedImageUri.toString() : null;

                // Thêm khách hàng mới vào cơ sở dữ liệu
                KhachHang khachHang = new KhachHang(0, tenKhachHang, diaChi, soDienThoai, imageUri);
                khachHangDAO.insertKhachHang(khachHang);

                // Lấy lại danh sách khách hàng và cập nhật RecyclerView
                khachHangList = khachHangDAO.getAllKhachHang();
                khachHangAdapter.updateList(khachHangList);
            }
        });

        builder.setNegativeButton("Hủy", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    // Thay đổi dialog thông tin khách hàng
    private void showEditKhachHangDialog(KhachHang khachHang) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        // Custom tiêu đề chỉnh sửa khách hàng
        View customTitleView = LayoutInflater.from(this).inflate(R.layout.dialog_title, null);
        builder.setCustomTitle(customTitleView);

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_khachhang, null);
        builder.setView(view);

        dialogIvKhachHang = view.findViewById(R.id.ivKhachHang);
        final EditText etTenKhachHang = view.findViewById(R.id.etTenKhachHang);
        final EditText etDiaChi = view.findViewById(R.id.etDiaChi);
        final EditText etSoDienThoai = view.findViewById(R.id.etSoDienThoai);

        // Hiển thị thông tin khách hàng trong dialog
        etTenKhachHang.setText(khachHang.getTenKhachHang());
        etDiaChi.setText(khachHang.getDiaChi());
        etSoDienThoai.setText(khachHang.getSoDienThoai());
        if (khachHang.getImageUri() != null && !khachHang.getImageUri().isEmpty()) {
            dialogIvKhachHang.setImageURI(Uri.parse(khachHang.getImageUri()));
        } else {
            dialogIvKhachHang.setImageResource(R.drawable.profile);
        }

        dialogIvKhachHang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImageChooser();
            }
        });

        builder.setPositiveButton("Lưu", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String tenKhachHang = etTenKhachHang.getText().toString();
                String diaChi = etDiaChi.getText().toString();
                String soDienThoai = etSoDienThoai.getText().toString();
                String imageUri = selectedImageUri != null ? selectedImageUri.toString() : khachHang.getImageUri();

                // Cập nhật thông tin khách hàng trong cơ sở dữ liệu
                khachHang.setTenKhachHang(tenKhachHang);
                khachHang.setDiaChi(diaChi);
                khachHang.setSoDienThoai(soDienThoai);
                khachHang.setImageUri(imageUri);
                khachHangDAO.updateKhachHang(khachHang);

                // Lấy lại danh sách khách hàng và cập nhật RecyclerView
                khachHangList = khachHangDAO.getAllKhachHang();
                khachHangAdapter.updateList(khachHangList);
            }
        });

        builder.setNegativeButton("Hủy", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }


    // Xoá khách hàng
    private void showDeleteConfirmationDialog(final KhachHang khachHang, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xác nhận xóa");
        builder.setMessage("Bạn có chắc chắn muốn xóa khách hàng này không?");

        builder.setPositiveButton("Xóa", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                khachHangDAO.deleteKhachHang(khachHang.getMaKhachHang());
                khachHangList.remove(position);
                khachHangAdapter.notifyItemRemoved(position);
                dialog.dismiss();
            }
        });

        builder.setNegativeButton("Hủy", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                khachHangAdapter.notifyItemChanged(position);
                dialog.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }


    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_READ_EXTERNAL_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Quyền đã được cấp, bạn có thể tiếp tục
            } else {
                // Quyền bị từ chối
                Toast.makeText(this, "Bạn cần cấp quyền truy cập thư viện ảnh để sử dụng chức năng này", Toast.LENGTH_SHORT).show();
            }
        }
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            // Cập nhật ImageView trong Dialog với ảnh đã chọn
            if (dialogIvKhachHang != null && selectedImageUri != null) {
                dialogIvKhachHang.setImageURI(selectedImageUri);
            }
        }
    }

}
