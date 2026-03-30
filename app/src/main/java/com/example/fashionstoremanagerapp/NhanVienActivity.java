package com.example.fashionstoremanagerapp;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fashionstoremanagerapp.dao.NhanVienDAO;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.example.fashionstoremanagerapp.adapter.NhanVienAdapter;
import com.example.fashionstoremanagerapp.database.DBHelper;
import com.example.fashionstoremanagerapp.model.NhanVien;

import java.util.ArrayList;
import java.util.List;


public class NhanVienActivity extends AppCompatActivity {

    // Các biến toàn cục
    private RecyclerView recyclerViewNhanVien;
    private NhanVienAdapter nhanVienAdapter;
    private NhanVienDAO nhanVienDAO;
    private DBHelper dbHelper;
    private List<NhanVien> nhanVienList;
    private EditText etSearchNhanVien;
    private Uri selectedImageUri; // Biến để lưu URI của ảnh đã chọn
    private ImageView dialogIvNhanVien; // ImageView trong dialog
    private FloatingActionButton fabAddNhanVien; // FloatingActionButton

    // Mã yêu cầu
    private static final int PICK_IMAGE_REQUEST = 1; // Chọn ảnh
    private static final int STORAGE_PERMISSION_REQUEST = 2; // Quyền lưu trữ

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nhanvien);

        // Ánh xạ view
        recyclerViewNhanVien = findViewById(R.id.recyclerViewNhanVien);
        etSearchNhanVien = findViewById(R.id.etSearchNhanVien);
        fabAddNhanVien = findViewById(R.id.fabAddNhanVien);

        // Yêu cầu quyền truy cập thư viện ảnh nếu cần
        checkAndRequestPermissions();

        // Thêm ItemTouchHelper vào RecyclerView
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(
        new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
                @Override
                public boolean onMove(
                        @NonNull RecyclerView recyclerView,
                        @NonNull RecyclerView.ViewHolder viewHolder,
                        @NonNull RecyclerView.ViewHolder target
                ) {
                    // Không hỗ trợ di chuyển item
                    return false;
                }

                @Override
                public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                    // Xử lý khi vuốt, hiển thị dialog xác nhận xóa
                    showDeleteConfirmationDialog(viewHolder.getAdapterPosition());
                }
            }
        );

        // Gắn ItemTouchHelper vào RecyclerView
        itemTouchHelper.attachToRecyclerView(recyclerViewNhanVien);

        // Khởi tạo DBHelper
        dbHelper = new DBHelper(this);
        nhanVienDAO = new NhanVienDAO(this);

        // Lấy danh sách nhân viên từ cơ sở dữ liệu
        nhanVienList = nhanVienDAO.getAllNhanVien();

        // Thiết lập LayoutManager cho RecyclerView
        recyclerViewNhanVien.setLayoutManager(new LinearLayoutManager(this));

        // Tạo adapter và gán cho RecyclerView
        nhanVienAdapter = new NhanVienAdapter(this, nhanVienList, new NhanVienAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(NhanVien nhanVien) {
                showEditNhanVienDialog(nhanVien);
            }
        });
        recyclerViewNhanVien.setAdapter(nhanVienAdapter);

        // Xử lý sự kiện thay đổi nội dung tìm kiếm
        etSearchNhanVien.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Không cần làm gì
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterNhanVien(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Không cần làm gì
            }
        });



        // Xử lý sự kiện bấm vào FloatingActionButton
        fabAddNhanVien.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddNhanVienDialog();
            }
        });
    }


    // Phương thức để lọc danh sách nhân viên dựa trên từ khóa tìm kiếm
    private void filterNhanVien(String keyword) {
        List<NhanVien> filteredList = new ArrayList<>();
        for (NhanVien nv : nhanVienList) {
            if (nv.getTenNhanVien().toLowerCase().contains(keyword.toLowerCase()) ||
                    nv.getSoDienThoai().toLowerCase().contains(keyword.toLowerCase())) {
                filteredList.add(nv);
            }
        }
        nhanVienAdapter.updateList(filteredList);
    }

    // Phương thức để mở trình chọn ảnh
    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }


    // Phương thức để hiển thị dialog chỉnh sửa thông tin nhân viên
    private void showEditNhanVienDialog(final NhanVien nhanVien) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_nhanvien, null);
        builder.setView(view);

        dialogIvNhanVien = view.findViewById(R.id.ivNhanVien);
        final EditText etMaNhanVien = view.findViewById(R.id.etMaNhanVien);
        final EditText etTenNhanVien = view.findViewById(R.id.etTenNhanVien);
        final EditText etSoDienThoai = view.findViewById(R.id.etSoDienThoai);
        final EditText etLuong = view.findViewById(R.id.etLuong);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        // Hiển thị thông tin nhân viên trong dialog
        etMaNhanVien.setText(String.valueOf(nhanVien.getMaNhanVien()));
        etTenNhanVien.setText(nhanVien.getTenNhanVien());
        etSoDienThoai.setText(nhanVien.getSoDienThoai());
        etLuong.setText(String.valueOf(nhanVien.getLuong()));
        if (nhanVien.getImageUri() != null && !nhanVien.getImageUri().isEmpty()) {
            dialogIvNhanVien.setImageURI(Uri.parse(nhanVien.getImageUri()));
        } else {
            dialogIvNhanVien.setImageResource(R.drawable.profile);
        }

        dialogIvNhanVien.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImageChooser();
            }
        });

        AlertDialog dialog = builder.create();

        // Xử lý sự kiện bấm vào nút "Lưu"
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    nhanVien.setTenNhanVien(etTenNhanVien.getText().toString());
                    nhanVien.setSoDienThoai(etSoDienThoai.getText().toString());
                    nhanVien.setLuong(Double.parseDouble(etLuong.getText().toString()));
                    if (selectedImageUri != null) {
                        nhanVien.setImageUri(selectedImageUri.toString());
                    }
                    nhanVienDAO.updateNhanVien(nhanVien);

                    nhanVienList = nhanVienDAO.getAllNhanVien(); // Cập nhật danh sách
                    nhanVienAdapter.updateList(nhanVienList); // Đồng bộ adapter

                    Toast.makeText(NhanVienActivity.this, "Đã cập nhật thông tin nhân viên", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(NhanVienActivity.this, "Lỗi khi cập nhật thông tin nhân viên", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Xử lý sự kiện bấm vào nút "Hủy"
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Đóng dialog một cách trang nhã
                dialog.dismiss();
            }
        });

        dialog.show();
    }


    private void showAddNhanVienDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_nhanvien, null);
        builder.setView(view);

        dialogIvNhanVien = view.findViewById(R.id.ivNhanVien);
        final EditText etMaNhanVien = view.findViewById(R.id.etMaNhanVien);
        final EditText etTenNhanVien = view.findViewById(R.id.etTenNhanVien);
        final EditText etSoDienThoai = view.findViewById(R.id.etSoDienThoai);
        final EditText etLuong = view.findViewById(R.id.etLuong);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        // Đặt mã nhân viên mới
        etMaNhanVien.setText(String.valueOf(nhanVienDAO.getNewMaNhanVien()));
        etTenNhanVien.setText("");
        etSoDienThoai.setText("");
        etLuong.setText("");
        dialogIvNhanVien.setImageResource(R.drawable.profile); // Đặt ảnh mặc định

        dialogIvNhanVien.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImageChooser();
            }
        });

        AlertDialog dialog = builder.create();

        // Xử lý sự kiện bấm vào nút "Lưu"
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    String tenNhanVien = etTenNhanVien.getText().toString();
                    String soDienThoai = etSoDienThoai.getText().toString();
                    double luong = Double.parseDouble(etLuong.getText().toString());
                    String imageUri = selectedImageUri != null ? selectedImageUri.toString() : "";
                    NhanVien nhanVien = new NhanVien(nhanVienDAO.getNewMaNhanVien(), tenNhanVien, soDienThoai, luong, imageUri);
                    // Thêm nhân viên vào cơ sở dữ liệu
                    nhanVienDAO.addNhanVien(nhanVien);
                    // Cập nhật danh sách và RecyclerView
                    nhanVienList = nhanVienDAO.getAllNhanVien();
                    nhanVienAdapter.updateList(nhanVienList);
                    Toast.makeText(NhanVienActivity.this, "Đã thêm nhân viên mới", Toast.LENGTH_SHORT).show();
                    dialog.dismiss(); // Đóng dialog sau khi thêm nhân viên
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(NhanVienActivity.this, "Lỗi khi thêm nhân viên mới", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Xử lý sự kiện bấm vào nút "Hủy"
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Đóng dialog
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    // Xoá nhân viên
    private void showDeleteConfirmationDialog(int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xác nhận xóa");
        builder.setMessage("Bạn có chắc chắn muốn xóa nhân viên này không?");

        builder.setPositiveButton("Xóa", null);  // Đặt null để tùy chỉnh sau
        builder.setNegativeButton("Hủy", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Hủy thao tác xóa và khôi phục trạng thái ban đầu của RecyclerView
                nhanVienAdapter.notifyItemChanged(position);
                dialog.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();

        // Tùy chỉnh màu sắc của nút Xóa thành màu đỏ
        Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        positiveButton.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
        positiveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Xóa nhân viên từ cơ sở dữ liệu và cập nhật RecyclerView
                NhanVien nhanVien = nhanVienList.get(position);
                nhanVienDAO.deleteNhanVien(nhanVien.getMaNhanVien());
                nhanVienList.remove(position);
                nhanVienAdapter.notifyItemRemoved(position);
                Toast.makeText(NhanVienActivity.this, "Đã xóa nhân viên", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });
    }



    // Phương thức để xử lý kết quả trả về từ trình chọn ảnh
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();

            // Cấp quyền duy trì nếu cần thiết
            try {
                int takeFlags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                getContentResolver().takePersistableUriPermission(selectedImageUri, takeFlags);

                // Gán URI cho ImageView
                dialogIvNhanVien.setImageURI(selectedImageUri);
            } catch (SecurityException e) {
                e.printStackTrace();
            }
        }
    }



    private void checkAndRequestPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, STORAGE_PERMISSION_REQUEST);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Quyền đã được cấp
            } else {
                Toast.makeText(this, "Quyền truy cập thư viện ảnh bị từ chối", Toast.LENGTH_SHORT).show();
            }
        }
    }


}




