package com.example.fashionstoremanagerapp;

import android.graphics.Color;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.example.fashionstoremanagerapp.adapter.TopProductAdapter;
import com.example.fashionstoremanagerapp.dao.SanPhamDAO;
import com.example.fashionstoremanagerapp.model.Product;

import java.util.ArrayList;
import java.util.List;

public class TopProductsActivity extends AppCompatActivity {
    private PieChart pieChart;
    private RecyclerView recyclerViewTopProducts;
    private TopProductAdapter topProductAdapter;
    private SanPhamDAO sanPhamDAO;
    private List<Product> topProductsList;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_top_products);

        pieChart = findViewById(R.id.pieChart);
        recyclerViewTopProducts = findViewById(R.id.recyclerViewTopProducts);

        sanPhamDAO = new SanPhamDAO(this);
        topProductsList = sanPhamDAO.getTop5Products();

        setupPieChart();
        loadChartData();
        setupRecyclerView();
    }

    private void setupPieChart() {
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(android.R.color.transparent);
        pieChart.setTransparentCircleRadius(58f);
        pieChart.setRotationEnabled(true);
        pieChart.setUsePercentValues(true);
        pieChart.setEntryLabelTextSize(12f);

        pieChart.animateY(3500, Easing.EaseInOutQuad);
        pieChart.setHoleRadius(40f); // Kích thước lỗ trống
        pieChart.setTransparentCircleRadius(45f); // Kích thước vòng tròn trong suốt

        Legend legend = pieChart.getLegend();
        legend.setTextSize(12f);
        legend.setFormSize(10f);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setWordWrapEnabled(true);
        legend.setMaxSizePercent(0.75f);
        legend.setDrawInside(false);

    }

    private void loadChartData() {
        ArrayList<PieEntry> entries = new ArrayList<>();

        for (Product product : topProductsList) {
            entries.add(new PieEntry((float) product.getPrice(), product.getProductName()));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Top 5 Sản phẩm");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);
        dataSet.setValueTextSize(14f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData pieData = new PieData(dataSet);
        pieData.setValueFormatter(new PercentFormatter());
        pieData.setValueTextSize(12f);
        pieData.setValueTextColor(Color.BLACK);

        pieChart.setData(pieData);
        pieChart.invalidate(); // Refresh biểu đồ
    }


    private void setupRecyclerView() {
        recyclerViewTopProducts.setLayoutManager(new LinearLayoutManager(this));
        topProductAdapter = new TopProductAdapter(this, topProductsList);
        recyclerViewTopProducts.setAdapter(topProductAdapter);
    }
}
