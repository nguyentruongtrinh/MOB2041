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

import com.example.fashionstoremanagerapp.R;
import com.example.fashionstoremanagerapp.model.Product;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class TopProductAdapter extends RecyclerView.Adapter<TopProductAdapter.TopProductViewHolder> {

    private Context context;
    private List<Product> topProductList;

    public TopProductAdapter(Context context, List<Product> topProductList) {
        this.context = context;
        this.topProductList = topProductList;
    }

    @NonNull
    @Override
    public TopProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_top_product, parent, false);
        return new TopProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TopProductViewHolder holder, int position) {
        Product product = topProductList.get(position);
        holder.tvProductName.setText(product.getProductName());
        holder.tvCategory.setText("Loại: " + product.getCategoryName());

        // Định dạng tổng giá trị hóa đơn thành định dạng VND
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
        String formattedRevenue = formatter.format(product.getPrice()) + " VND";
        holder.tvPrice.setText("Tổng doanh thu: " + formattedRevenue);

        holder.tvQuantity.setText("Lượt bán chạy: " + String.valueOf(product.getQuantity()));
        holder.tvDescription.setText("Mô tả: " + product.getDescription());

        if (product.getImageUri() != null && !product.getImageUri().isEmpty()) {
            holder.productImage.setImageURI(Uri.parse(product.getImageUri()));
        }
    }

    @Override
    public int getItemCount() {
        return topProductList.size();
    }

    public static class TopProductViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView tvProductName, tvCategory, tvPrice, tvQuantity, tvDescription;

        public TopProductViewHolder(@NonNull View itemView) {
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
