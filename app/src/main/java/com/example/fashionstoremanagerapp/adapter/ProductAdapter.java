package com.example.fashionstoremanagerapp.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fashionstoremanagerapp.MainActivity;
import com.example.fashionstoremanagerapp.model.Product;
import com.example.fashionstoremanagerapp.R;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context;
    private List<Product> productList;

    public ProductAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.tvProductName.setText(product.getProductName());
        holder.tvCategory.setText("Loại: " + product.getCategoryName());

        // Định dạng tổng giá trị hóa đơn thành định dạng VND
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
        String formattedPrice = formatter.format(product.getPrice()) + " VND";
        holder.tvPrice.setText("Giá Bán: " + formattedPrice);

        holder.tvQuantity.setText("Số Lượng: " + String.valueOf(product.getQuantity()));
        holder.tvDescription.setText("Mô tả: " + product.getDescription());

        if (product.getImageUri() != null && !product.getImageUri().isEmpty()) {
            holder.productImage.setImageURI(Uri.parse(product.getImageUri()));
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (context instanceof MainActivity) {
                    ((MainActivity) context).showEditProductDialog(product);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView tvProductName, tvCategory, tvPrice, tvQuantity, tvDescription;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.product_image);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvDescription = itemView.findViewById(R.id.tvDescription);
        }
    }
}

