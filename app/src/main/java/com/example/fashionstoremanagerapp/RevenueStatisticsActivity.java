package com.example.fashionstoremanagerapp;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.example.fashionstoremanagerapp.dao.HoaDonDAO;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class RevenueStatisticsActivity extends AppCompatActivity {

    private EditText startDate, endDate;
    private Button btnGenerateReport;
    private TextView totalRevenue;
    private LineChart lineChart;
    private Calendar calendar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_revenue_statistics);

        startDate = findViewById(R.id.startDate);
        endDate = findViewById(R.id.endDate);
        btnGenerateReport = findViewById(R.id.btnGenerateReport);
        totalRevenue = findViewById(R.id.totalRevenue);
        lineChart = findViewById(R.id.lineChart);
        calendar = Calendar.getInstance();

        setupDatePicker(startDate);
        setupDatePicker(endDate);

        btnGenerateReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String start = startDate.getText().toString();
                String end = endDate.getText().toString();
                if (!start.isEmpty() && !end.isEmpty()) {
                    generateRevenueReport(start, end);
                }
            }
        });
    }

    private void setupDatePicker(final EditText editText) {
        editText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new DatePickerDialog(RevenueStatisticsActivity.this, (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                    editText.setText(sdf.format(calendar.getTime()));
                }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
            }
        });
    }

    private void generateRevenueReport(String start, String end) {
        HoaDonDAO hoaDonDAO = new HoaDonDAO(this);
        List<Entry> entries = hoaDonDAO.getRevenueData(start, end);
        if (entries != null && !entries.isEmpty()) {
            displayLineChart(entries);
            displayTotalRevenue(entries);
        }
    }

    private void displayLineChart(List<Entry> entries) {
        ArrayList<String> labels = new ArrayList<>();

        for (Entry entry : entries) {
            labels.add(entry.getX() + ""); // giả sử giá trị x là ngày
        }

        LineDataSet dataSet = new LineDataSet(entries, "Doanh thu");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(ColorTemplate.getHoloBlue());
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(5f);
        dataSet.setCircleColor(ColorTemplate.COLORFUL_COLORS[0]);
        dataSet.setValueTextSize(10f);
        dataSet.setDrawValues(true);
        dataSet.setHighlightEnabled(true);
        dataSet.setDrawHighlightIndicators(true);
        dataSet.setHighLightColor(Color.RED);

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setLabelRotationAngle(-45); // Xoay nhãn trục x để dễ đọc

        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setDrawGridLines(false);
        leftAxis.setAxisMinimum(0f); // Đặt giá trị tối thiểu của trục y

        YAxis rightAxis = lineChart.getAxisRight();
        rightAxis.setEnabled(false); // Ẩn trục y bên phải


        lineChart.getAxisRight().setEnabled(false);
        lineChart.setVisibility(View.VISIBLE);
        lineChart.invalidate(); // refresh biểu đồ
        lineChart.setScaleEnabled(true);
        lineChart.setPinchZoom(true);
        lineChart.setBackgroundColor(Color.WHITE); // Thay đổi màu nền biểu đồ
        lineChart.getXAxis().setTextColor(Color.BLACK); // Thay đổi màu chữ của trục x
        lineChart.getAxisLeft().setTextColor(Color.BLACK); // Thay đổi màu chữ của trục y
        lineChart.getDescription().setEnabled(false); // Ẩn mô tả mặc định
        lineChart.getLegend().setEnabled(true); // Hiển thị chú thích
        lineChart.setHighlightPerDragEnabled(true);
        lineChart.setHighlightPerTapEnabled(true);
        lineChart.animateX(3500, Easing.EaseInOutQuad);
        lineChart.animateY(4500, Easing.EaseInOutElastic);
        lineChart.animateXY(3500, 4500, Easing.EaseInOutCubic);

    }


    private void displayTotalRevenue(List<Entry> entries) {
        float totalRevenueValue = 0f;
        for (Entry entry : entries) {
            totalRevenueValue += entry.getY();
        }
        // Định dạng số liệu thành tiền tệ Việt Nam
        NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        String formattedRevenue = currencyFormatter.format(totalRevenueValue);

        totalRevenue.setText(String.format("Tổng doanh thu: %s", formattedRevenue));
    }


}
