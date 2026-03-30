package com.example.fashionstoremanagerapp;

import android.app.Dialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build;
import android.provider.MediaStore;
import android.view.View;
import android.Manifest;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.pm.PackageManager;
import android.widget.Toast;
import androidx.recyclerview.widget.ItemTouchHelper;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.fashionstoremanagerapp.adapter.ProductAdapter;
import com.example.fashionstoremanagerapp.database.DBHelper;
import com.example.fashionstoremanagerapp.dao.SanPhamDAO;
import com.example.fashionstoremanagerapp.model.Product;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;


public class MainActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int REQUEST_READ_STORAGE = 2;

    private DBHelper dbHelper;
    private RecyclerView recyclerView;
    private ProductAdapter productAdapter;
    private SanPhamDAO sanPhamDAO;
    private List<Product> productList;
    private EditText edtSearch;
    private ImageView btnSearch;
    private FloatingActionButton fabAddProduct;
    private ImageView imgProductImage;
    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Khởi tạo các thành phần UI
        dbHelper = new DBHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        edtSearch = findViewById(R.id.edtSearch);
        btnSearch = findViewById(R.id.btnSearch);
        fabAddProduct = findViewById(R.id.fabAddProduct);
        sanPhamDAO = new SanPhamDAO(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Thêm ItemTouchHelper vào RecyclerView để xử lý vuốt
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Product product = productList.get(position);
                showDeleteProductDialog(product);
                productAdapter.notifyItemChanged(position); // Để giữ nguyên item sau khi vuốt
            }
        });

        itemTouchHelper.attachToRecyclerView(recyclerView);


        // Kiểm tra quyền đọc bộ nhớ ngoài
        checkStoragePermission();

        loadProducts("");


        btnSearch.setOnClickListener(v -> {
            String searchQuery = edtSearch.getText().toString().trim();
            loadProducts(searchQuery);
        });

        fabAddProduct.setOnClickListener(view -> showAddProductDialog());
    }

    private void checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ sử dụng READ_MEDIA_IMAGES
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        REQUEST_READ_STORAGE);
            }
        } else {
            // Android 12 trở xuống sử dụng READ_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        REQUEST_READ_STORAGE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_READ_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Quyền đã được cấp
            } else {
                // Quyền bị từ chối
                Toast.makeText(this, "Permission required to access images.", Toast.LENGTH_SHORT).show();
            }
        }
    }


    private void showAddProductDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_add_product);

        EditText edtProductName = dialog.findViewById(R.id.edtProductName);
        EditText edtProductPrice = dialog.findViewById(R.id.edtProductPrice);
        EditText edtProductQuantity = dialog.findViewById(R.id.edtProductQuantity);
        EditText edtProductDescription = dialog.findViewById(R.id.edtProductDescription);
        Spinner spinnerCategory = dialog.findViewById(R.id.spinnerCategory);
        imgProductImage = dialog.findViewById(R.id.imgProductImage);
        Button btnCancel = dialog.findViewById(R.id.btnCancel);
        Button btnSave = dialog.findViewById(R.id.btnSave);

        // Load loại sản phẩm vào Spinner
        List<String> categories = getCategories();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        imgProductImage.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                // Mở thư viện ảnh
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, PICK_IMAGE_REQUEST);
            } else {
                // Yêu cầu quyền nếu chưa được cấp
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        REQUEST_READ_STORAGE);
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String name = edtProductName.getText().toString().trim();
            String price = edtProductPrice.getText().toString().trim();
            int quantity = Integer.parseInt(edtProductQuantity.getText().toString().trim());
            String description = edtProductDescription.getText().toString().trim();
            String category = spinnerCategory.getSelectedItem().toString();
            String imageUri = selectedImageUri != null ? selectedImageUri.toString() : "";

            // Thêm sản phẩm vào cơ sở dữ liệu
            sanPhamDAO.insertProduct(name, category, price, quantity, description, imageUri);

            // Tải lại danh sách sản phẩm
            loadProducts("");

            dialog.dismiss();
        });

        dialog.show();
    }

    public void showEditProductDialog(Product product) {
        final Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_add_product);

        EditText edtProductName = dialog.findViewById(R.id.edtProductName);
        EditText edtProductPrice = dialog.findViewById(R.id.edtProductPrice);
        EditText edtProductQuantity = dialog.findViewById(R.id.edtProductQuantity);
        EditText edtProductDescription = dialog.findViewById(R.id.edtProductDescription);
        Spinner spinnerCategory = dialog.findViewById(R.id.spinnerCategory);
        imgProductImage = dialog.findViewById(R.id.imgProductImage);
        Button btnCancel = dialog.findViewById(R.id.btnCancel);
        Button btnSave = dialog.findViewById(R.id.btnSave);

        // Load sản phẩm vào dialog
        edtProductName.setText(product.getProductName());
        edtProductPrice.setText(String.valueOf(product.getPrice()));
        edtProductQuantity.setText(String.valueOf(product.getQuantity()));
        edtProductDescription.setText(product.getDescription());

        // Load loại sản phẩm vào Spinner
        List<String> categories = getCategories();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        // Set category
        if (product.getCategoryName() != null) {
            int spinnerPosition = adapter.getPosition(product.getCategoryName());
            spinnerCategory.setSelection(spinnerPosition);
        }

        // Load ảnh
        if (product.getImageUri() != null && !product.getImageUri().isEmpty()) {
            Uri imageUri = Uri.parse(product.getImageUri());
            try {
                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                imgProductImage.setImageBitmap(bitmap);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        }

        imgProductImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Mở thư viện ảnh
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, PICK_IMAGE_REQUEST);
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = edtProductName.getText().toString().trim();
                String price = edtProductPrice.getText().toString().trim();
                int quantity = Integer.parseInt(edtProductQuantity.getText().toString().trim());
                String description = edtProductDescription.getText().toString().trim();
                String category = spinnerCategory.getSelectedItem().toString();
                String imageUri = selectedImageUri != null ? selectedImageUri.toString() : product.getImageUri();

                // Cập nhật sản phẩm vào cơ sở dữ liệu
                sanPhamDAO.updateProduct(product.getProductId(), name, category, price, quantity, description, imageUri);

                // Tải lại danh sách sản phẩm
                loadProducts("");

                dialog.dismiss();
            }
        });

        dialog.show();
    }

    public void showDeleteProductDialog(Product product) {
        final Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_delete_product);

        Button btnCancel = dialog.findViewById(R.id.btnCancel);
        Button btnDelete = dialog.findViewById(R.id.btnDelete);

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sanPhamDAO.deleteProduct(product.getProductId());

                // Tải lại danh sách sản phẩm
                loadProducts("");

                dialog.dismiss();
            }
        });

        dialog.show();
    }




    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            try {
                InputStream inputStream = getContentResolver().openInputStream(selectedImageUri);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                imgProductImage.setImageBitmap(bitmap);
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        }
    }

    private List<String> getCategories() {
        List<String> categories = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT tenLoai FROM Loai", null);
        if (cursor.moveToFirst()) {
            do {
                String category = cursor.getString(0);
                categories.add(category);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return categories;
    }

    private void loadProducts(String searchQuery) {
        productList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;

        if (searchQuery.isEmpty()) {
            cursor = db.rawQuery("SELECT SanPham.maSanPham, SanPham.tenSanPham, Loai.tenLoai, SanPham.giaMua, SanPham.soLuong, SanPham.moTa, SanPham.imageUri " +
                    "FROM SanPham " +
                    "INNER JOIN Loai ON SanPham.maLoai = Loai.maLoai", null);
        } else {
            cursor = db.rawQuery("SELECT SanPham.maSanPham, SanPham.tenSanPham, Loai.tenLoai, SanPham.giaMua, SanPham.soLuong, SanPham.moTa, SanPham.imageUri " +
                    "FROM SanPham " +
                    "INNER JOIN Loai ON SanPham.maLoai = Loai.maLoai " +
                    "WHERE SanPham.tenSanPham LIKE ?", new String[]{"%" + searchQuery + "%"});
        }

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    int productId = cursor.getInt(0);
                    String productName = cursor.getString(1);
                    String categoryName = cursor.getString(2);
                    double price = cursor.getDouble(3);
                    int quantity = cursor.getInt(4);
                    String description = cursor.getString(5);
                    String imageUri = cursor.getString(6); // Lấy đường dẫn ảnh
                    productList.add(new Product(productId, productName, categoryName, price, quantity, description, imageUri));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }

        productAdapter = new ProductAdapter(this, productList);
        recyclerView.setAdapter(productAdapter);
    }
}

