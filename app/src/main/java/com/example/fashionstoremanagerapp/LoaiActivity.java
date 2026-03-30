package com.example.fashionstoremanagerapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.text.Editable;
import android.text.TextWatcher;
import androidx.recyclerview.widget.ItemTouchHelper;

import com.example.fashionstoremanagerapp.adapter.LoaiAdapter;
import com.example.fashionstoremanagerapp.database.DBHelper;
import com.example.fashionstoremanagerapp.model.Loai;
import com.example.fashionstoremanagerapp.dao.LoaiDAO;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class LoaiActivity extends AppCompatActivity {

    private EditText etSearchLoai;
    private ImageView ivSearchLoai;
    private RecyclerView recyclerViewLoai;
    private LoaiAdapter loaiAdapter;
    private LoaiDAO loaiDAO;
    private DBHelper dbHelper;
    private List<Loai> loaiList;
    private FloatingActionButton fabAddLoai;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loai);

        loaiDAO = new LoaiDAO(this);

        // Ánh xạ view
        etSearchLoai = findViewById(R.id.etSearchLoai);
        ivSearchLoai = findViewById(R.id.ivSearchLoai);
        recyclerViewLoai = findViewById(R.id.recyclerViewLoai);
        fabAddLoai = findViewById(R.id.fabAddLoai);

        // Khởi tạo DBHelper
        dbHelper = new DBHelper(this);

        // Lấy danh sách loại từ cơ sở dữ liệu
        loaiList = loaiDAO.getAllLoai();

        // Cấu hình RecyclerView
        recyclerViewLoai.setLayoutManager(new LinearLayoutManager(this));
        loaiAdapter = new LoaiAdapter(this, loaiList, new LoaiAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Loai loai) {
                showEditLoaiDialog(loai);
            }
        });
        recyclerViewLoai.setAdapter(loaiAdapter);

        // Xử lý sự kiện FloatingActionButton
        fabAddLoai.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddLoaiDialog();
            }
        });

        // Xử lý sự kiện nút tìm kiếm
        ivSearchLoai.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String keyword = etSearchLoai.getText().toString().trim();
                filterLoai(keyword);
            }
        });

        // Xử lý sự kiện khi người dùng nhập vào ô tìm kiếm
        etSearchLoai.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Không cần xử lý
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterLoai(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Không cần xử lý
            }
        });

        // Thiết lập ItemTouchHelper để vuốt xóa
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                return false; // Không cần xử lý kéo-thả
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                // Lấy vị trí của item bị vuốt
                int position = viewHolder.getAdapterPosition();
                Loai loai = loaiAdapter.getItem(position);

                // Hiển thị dialog xác nhận xóa
                showDeleteConfirmationDialog(loai, position);
            }
        });

        // Gắn ItemTouchHelper vào RecyclerView
        itemTouchHelper.attachToRecyclerView(recyclerViewLoai);

    }

    // Lọc danh sách loại theo từ khóa
    private void filterLoai(String keyword) {
        if (keyword.isEmpty()) {
            loaiAdapter.updateList(loaiList); // Hiển thị lại danh sách đầy đủ
            return;
        }

        List<Loai> filteredList = new ArrayList<>();
        for (Loai loai : loaiList) {
            if (loai.getTenLoai().toLowerCase().contains(keyword.toLowerCase())) {
                filteredList.add(loai);
            }
        }
        loaiAdapter.updateList(filteredList);
    }



    // Phương thức hiển thị dialog thêm loại sản phẩm
    private void showAddLoaiDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_loai, null);
        builder.setView(view);

        final EditText etMaLoai = view.findViewById(R.id.etMaLoai);
        final EditText etTenLoai = view.findViewById(R.id.etTenLoai);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        // Đặt mã loại mới tự động
        etMaLoai.setText(String.valueOf(loaiDAO.getNewMaLoai()));
        etTenLoai.setText("");

        AlertDialog dialog = builder.create();

        // Xử lý sự kiện bấm vào nút "Lưu"
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    String tenLoai = etTenLoai.getText().toString();
                    int maLoai = Integer.parseInt(etMaLoai.getText().toString());
                    Loai loai = new Loai(maLoai, tenLoai);
                    // Thêm loại vào cơ sở dữ liệu
                    loaiDAO.addLoai(loai);
                    // Cập nhật danh sách và RecyclerView
                    loaiList = loaiDAO.getAllLoai();
                    loaiAdapter.updateList(loaiList);
                    Toast.makeText(LoaiActivity.this, "Đã thêm loại mới", Toast.LENGTH_SHORT).show();
                    dialog.dismiss(); // Đóng dialog sau khi thêm loại
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(LoaiActivity.this, "Lỗi khi thêm loại mới", Toast.LENGTH_SHORT).show();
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

    // Phương thức hiển thị dialog chỉnh sửa loại sản phẩm
    private void showEditLoaiDialog(final Loai loai) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_loai, null);
        builder.setView(view);

        final EditText etMaLoai = view.findViewById(R.id.etMaLoai);
        final EditText etTenLoai = view.findViewById(R.id.etTenLoai);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        // Hiển thị thông tin loại trong dialog
        etMaLoai.setText(String.valueOf(loai.getMaLoai()));
        etTenLoai.setText(loai.getTenLoai());

        AlertDialog dialog = builder.create();

        // Xử lý sự kiện bấm vào nút "Lưu"
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    loai.setTenLoai(etTenLoai.getText().toString());
                    // Cập nhật thông tin loại trong cơ sở dữ liệu
                    loaiDAO.updateLoai(loai);
                    // Cập nhật danh sách và RecyclerView
                    loaiList = loaiDAO.getAllLoai();
                    loaiAdapter.updateList(loaiList);
                    Toast.makeText(LoaiActivity.this, "Đã cập nhật thông tin loại", Toast.LENGTH_SHORT).show();
                    dialog.dismiss(); // Đóng dialog sau khi lưu thông tin
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(LoaiActivity.this, "Lỗi khi cập nhật thông tin loại", Toast.LENGTH_SHORT).show();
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

    private void showDeleteConfirmationDialog(Loai loai, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xóa Loại Sản Phẩm");
        builder.setMessage("Bạn có chắc chắn muốn xóa loại sản phẩm \"" + loai.getTenLoai() + "\" không?");
        builder.setPositiveButton("Xóa", (dialog, which) -> {
            // Xóa loại sản phẩm khỏi cơ sở dữ liệu
            loaiDAO.deleteLoai(loai.getMaLoai());

            // Cập nhật danh sách hiển thị
            loaiList.remove(position);
            loaiAdapter.notifyItemRemoved(position);

            Toast.makeText(LoaiActivity.this, "Đã xóa loại sản phẩm", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Hủy", (dialog, which) -> {
            // Hủy xóa, khôi phục trạng thái của item
            loaiAdapter.notifyItemChanged(position);
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

}
