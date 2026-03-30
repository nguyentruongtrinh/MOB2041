package com.example.fashionstoremanagerapp;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fashionstoremanagerapp.adapter.HoaDonAdapter;
import com.example.fashionstoremanagerapp.dao.HoaDonDAO;
import com.example.fashionstoremanagerapp.database.DBHelper;
import com.example.fashionstoremanagerapp.model.HoaDon;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class HoaDonActivity extends AppCompatActivity {
    private RecyclerView recyclerViewHoaDon;
    private HoaDonAdapter hoaDonAdapter;
    private HoaDonDAO hoaDonDAO;
    private List<HoaDon> hoaDonList;
    private FloatingActionButton fabAddHoaDon;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hoa_don);

        EditText etSearch = findViewById(R.id.etSearch);
        recyclerViewHoaDon = findViewById(R.id.recyclerViewHoaDon);
        fabAddHoaDon = findViewById(R.id.fabAddHoaDon);

        hoaDonDAO = new HoaDonDAO(this);
        hoaDonList = hoaDonDAO.getAllHoaDon();

        recyclerViewHoaDon.setLayoutManager(new LinearLayoutManager(this));
        hoaDonAdapter = new HoaDonAdapter(hoaDonList, new HoaDonAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(HoaDon hoaDon) {
                showEditHoaDonDialog(hoaDon);
            }
        }, new HoaDonAdapter.OnItemSwipeListener() {
            @Override
            public void onItemSwipe(int position) {
                showDeleteConfirmationDialog(position);
            }
        });
        recyclerViewHoaDon.setAdapter(hoaDonAdapter);

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(hoaDonAdapter.getItemTouchHelperCallback());
        itemTouchHelper.attachToRecyclerView(recyclerViewHoaDon);

        fabAddHoaDon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddHoaDonDialog();
            }
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterHoaDon(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        loadHoaDonList();
    }

    private void filterHoaDon(String keyword) {
        List<HoaDon> filteredList = new ArrayList<>();
        for (HoaDon hoaDon : hoaDonList) {
            if (hoaDon.getTenKhachHang().toLowerCase().contains(keyword.toLowerCase()) ||
                    hoaDon.getTenNhanVien().toLowerCase().contains(keyword.toLowerCase()) ||
                    hoaDon.getTenSanPham().toLowerCase().contains(keyword.toLowerCase())) {
                filteredList.add(hoaDon);
            }
        }
        Log.d("HoaDonActivity", "Filtered list size: " + filteredList.size());
        hoaDonAdapter.updateList(filteredList);
    }

    private void loadHoaDonList() {
        hoaDonList = hoaDonDAO.getAllHoaDon();
        Log.d("HoaDonActivity", "Loaded HoaDonList size: " + hoaDonList.size());
        hoaDonAdapter.updateList(hoaDonList);
    }

    private void showAddHoaDonDialog() {
        showEditHoaDonDialog(null);
    }

    private void showEditHoaDonDialog(@Nullable HoaDon hoaDon) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.RoundedDialog);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_hoa_don, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();

        // Thiết lập layout parameters để điều chỉnh kích thước của dialog
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                dialog.getWindow().setBackgroundDrawableResource(R.drawable.rounded_corner);
                dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
        });

        Spinner spinnerKhachHang = view.findViewById(R.id.spinnerKhachHang);
        Spinner spinnerNhanVien = view.findViewById(R.id.spinnerNhanVien);
        Spinner spinnerSanPham = view.findViewById(R.id.spinnerSanPham);
        EditText etNgayMua = view.findViewById(R.id.etNgayMua);
        EditText etSoLuong = view.findViewById(R.id.etSoLuong);  // Thêm EditText để nhập số lượng
        TextView tvGiaMua = view.findViewById(R.id.tvGiaMua);
        CheckBox cbTrangThai = view.findViewById(R.id.cbTrangThai);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        // Lấy danh sách Khách Hàng, Nhân Viên, Sản Phẩm từ DB
        List<String> khachHangList = hoaDonDAO.getKhachHangNames();
        List<String> nhanVienList = hoaDonDAO.getNhanVienNames();
        List<String> sanPhamList = hoaDonDAO.getSanPhamNames();

        // Thiết lập Adapter cho Spinner
        ArrayAdapter<String> khachHangAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, khachHangList);
        khachHangAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerKhachHang.setAdapter(khachHangAdapter);

        ArrayAdapter<String> nhanVienAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nhanVienList);
        nhanVienAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerNhanVien.setAdapter(nhanVienAdapter);

        ArrayAdapter<String> sanPhamAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sanPhamList);
        sanPhamAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSanPham.setAdapter(sanPhamAdapter);

        if (hoaDon != null) {
            spinnerKhachHang.setSelection(khachHangList.indexOf(hoaDon.getTenKhachHang()));
            spinnerNhanVien.setSelection(nhanVienList.indexOf(hoaDon.getTenNhanVien()));
            spinnerSanPham.setSelection(sanPhamList.indexOf(hoaDon.getTenSanPham()));
            etNgayMua.setText(hoaDon.getNgayMua());
            etSoLuong.setText(String.valueOf(hoaDon.getSoLuong()));  // Hiển thị số lượng

            // Định dạng số tiền theo tiền Việt Nam
            double giaMua = hoaDon.getGia() * hoaDon.getSoLuong();
            String formattedGia = String.format("%,.0f", giaMua) + " VNĐ";
            tvGiaMua.setText(formattedGia);

            cbTrangThai.setChecked(hoaDon.getTrangThai().equals("Đã thanh toán"));
        }

        // Xử lý chọn ngày
        etNgayMua.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final Calendar calendar = Calendar.getInstance();
                int year = calendar.get(Calendar.YEAR);
                int month = calendar.get(Calendar.MONTH);
                int day = calendar.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(HoaDonActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                        etNgayMua.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year);
                    }
                }, year, month, day);
                datePickerDialog.show();
            }
        });

        // Xử lý chọn sản phẩm và cập nhật giá
        spinnerSanPham.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                double giaSanPham = hoaDonDAO.getGiaSanPham(sanPhamList.get(position));
                int soLuong = 1;
                if (!etSoLuong.getText().toString().isEmpty()) {
                    soLuong = Integer.parseInt(etSoLuong.getText().toString());
                }

                // Định dạng số tiền theo tiền Việt Nam
                String formattedGiaSanPham = String.format("%,.0f", giaSanPham * soLuong) + " VNĐ";
                tvGiaMua.setText(formattedGiaSanPham);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                tvGiaMua.setText("");
            }
        });

        // Xử lý nhập số lượng và cập nhật giá
        etSoLuong.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!s.toString().isEmpty()) {
                    double giaSanPham = hoaDonDAO.getGiaSanPham((String) spinnerSanPham.getSelectedItem());
                    int soLuong = Integer.parseInt(s.toString());

                    // Định dạng số tiền theo tiền Việt Nam
                    String formattedGiaSanPham = String.format("%,.0f", giaSanPham * soLuong) + " VNĐ";
                    tvGiaMua.setText(formattedGiaSanPham);
                } else {
                    tvGiaMua.setText("");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    String tenKhachHang = (String) spinnerKhachHang.getSelectedItem();
                    String tenNhanVien = (String) spinnerNhanVien.getSelectedItem();
                    String tenSanPham = (String) spinnerSanPham.getSelectedItem();
                    String ngayMua = etNgayMua.getText().toString();
                    int soLuong = Integer.parseInt(etSoLuong.getText().toString());
                    boolean trangThai = cbTrangThai.isChecked();
                    double gia = hoaDonDAO.getGiaSanPham(tenSanPham);

                    if (hoaDon == null) {
                        // Thêm hóa đơn mới
                        hoaDonDAO.addHoaDon(tenKhachHang, tenNhanVien, tenSanPham, ngayMua, trangThai, gia, soLuong);
                        Toast.makeText(HoaDonActivity.this, "Đã thêm hóa đơn mới", Toast.LENGTH_SHORT).show();
                    } else {
                        // Cập nhật hóa đơn hiện tại
                        hoaDon.setTenKhachHang(tenKhachHang);
                        hoaDon.setTenNhanVien(tenNhanVien);
                        hoaDon.setTenSanPham(tenSanPham);
                        hoaDon.setNgayMua(ngayMua);
                        hoaDon.setSoLuong(soLuong);
                        hoaDon.setTrangThai(trangThai ? "Đã thanh toán" : "Chưa thanh toán");
                        hoaDon.setGia(gia);

                        // Log thông tin hóa đơn trước khi cập nhật
                        Log.d("HoaDonActivity", "Updating HoaDon: " + hoaDon.toString());

                        hoaDonDAO.updateHoaDon(hoaDon);
                        Toast.makeText(HoaDonActivity.this, "Đã cập nhật hóa đơn", Toast.LENGTH_SHORT).show();
                    }

                    // Cập nhật danh sách và RecyclerView
                    hoaDonList = hoaDonDAO.getAllHoaDon();
                    hoaDonAdapter.updateList(hoaDonList);
                    dialog.dismiss(); // Đóng dialog sau khi xử lý xong
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(HoaDonActivity.this, "Lỗi khi xử lý hóa đơn", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }


    private void showDeleteConfirmationDialog(final int position) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có muốn xóa hóa đơn này không?")
                .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // Xóa hóa đơn
                        HoaDon hoaDon = hoaDonList.get(position);
                        hoaDonDAO.deleteHoaDon(hoaDon.getMaHoaDon());
                        hoaDonList.remove(position);
                        hoaDonAdapter.notifyItemRemoved(position);
                        Toast.makeText(HoaDonActivity.this, "Đã xóa hóa đơn", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // Hoàn tác vuốt
                        hoaDonAdapter.notifyItemChanged(position);
                    }
                })
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

}
