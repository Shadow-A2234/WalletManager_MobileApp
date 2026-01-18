package com.abdixamin.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.components.YAxis;

import java.util.ArrayList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private TextView tvTotalSaldo, tvTargetDisplay;
    private Button btnKeHalamanTarget, btnTambahTransaksi;
    private ImageButton btnLogout; // Diubah menjadi ImageButton sesuai layout modern
    private LineChart lineChart;
    private RecyclerView rvTransaksi;
    private TransaksiAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Inisialisasi View
        tvTotalSaldo = findViewById(R.id.tvTotalSaldo);
        tvTargetDisplay = findViewById(R.id.tvTargetDisplay);
        btnTambahTransaksi = findViewById(R.id.btnTambahTransaksi);
        btnLogout = findViewById(R.id.btnLogout);
        lineChart = findViewById(R.id.lineChartDashboard);
        rvTransaksi = findViewById(R.id.rvTransaksi);
        btnKeHalamanTarget = findViewById(R.id.btnKeHalamanTarget);

        rvTransaksi.setLayoutManager(new LinearLayoutManager(this));

        // 2. Navigasi
        btnTambahTransaksi.setOnClickListener(v -> startActivity(new Intent(this, TambahTransaksiActivity.class)));
        btnKeHalamanTarget.setOnClickListener(v -> startActivity(new Intent(this, TargetActivity.class)));

        btnLogout.setOnClickListener(v -> {
            SharedPreferences pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE);
            pref.edit().clear().apply();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Memanggil refresh setiap kali kembali ke halaman ini (setelah Edit/Tambah/Hapus)
        refreshDashboard();
    }

    private void refreshDashboard() {
        SharedPreferences pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE);
        int userId = pref.getInt("user_id", 0);
        if (userId == 0) return;

        BaseApi api = RetrofitClient.getClient().create(BaseApi.class);

        // 1. Ambil Data Budget & Saldo Terbaru
        api.getStatusBudget(userId).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserResponse res = response.body();
                    // Gunakan angka dari server yang sudah dihitung ulang oleh PHP
                    tvTotalSaldo.setText("Rp " + String.format("%,d", res.getTotalSaldo()));
                    tvTargetDisplay.setText("Rp " + String.format("%,d", res.getTarget()));

                    // Update Grafik berdasarkan data terbaru
                    updateLineChart(res.getPemasukan(), res.getPengeluaran());
                }
            }
            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                Log.e("API_ERROR", "Gagal load saldo: " + t.getMessage());
            }
        });

        // 2. Ambil Riwayat Transaksi Terbaru
        api.getRiwayat(userId).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Refresh adapter dengan data terbaru dari database
                    adapter = new TransaksiAdapter(response.body().getData());
                    rvTransaksi.setAdapter(adapter);
                    adapter.notifyDataSetChanged();
                }
            }
            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                Log.e("API_ERROR", "Gagal load riwayat: " + t.getMessage());
            }
        });
    }

    private void updateLineChart(int pemasukan, int pengeluaran) {
        if (lineChart == null) return;

        ArrayList<Entry> entriesMasuk = new ArrayList<>();
        ArrayList<Entry> entriesKeluar = new ArrayList<>();

        // Titik data buatan untuk efek gelombang halus
        entriesMasuk.add(new Entry(0f, 0f));
        entriesMasuk.add(new Entry(1f, pemasukan * 0.4f));
        entriesMasuk.add(new Entry(2f, pemasukan * 1f));

        entriesKeluar.add(new Entry(0f, 0f));
        entriesKeluar.add(new Entry(1f, pengeluaran * 0.6f));
        entriesKeluar.add(new Entry(2f, pengeluaran * 1f));

        // Konfigurasi Dataset Pemasukan (Hijau)
        LineDataSet setMasuk = new LineDataSet(entriesMasuk, "Masuk");
        setMasuk.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        setMasuk.setColor(Color.parseColor("#2E7D32"));
        setMasuk.setLineWidth(3f);
        setMasuk.setDrawCircles(true);
        setMasuk.setCircleColor(Color.parseColor("#2E7D32"));
        setMasuk.setDrawValues(false);
        setMasuk.setDrawFilled(true);
        setMasuk.setFillDrawable(ContextCompat.getDrawable(this, R.drawable.fade_green));

        // Konfigurasi Dataset Pengeluaran (Merah)
        LineDataSet setKeluar = new LineDataSet(entriesKeluar, "Keluar");
        setKeluar.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        setKeluar.setColor(Color.parseColor("#F44336"));
        setKeluar.setLineWidth(3f);
        setKeluar.setDrawCircles(true);
        setKeluar.setCircleColor(Color.parseColor("#F44336"));
        setKeluar.setDrawValues(false);
        setKeluar.setDrawFilled(true);
        setKeluar.setFillDrawable(ContextCompat.getDrawable(this, R.drawable.fade_red));

        LineData data = new LineData(setMasuk, setKeluar);
        lineChart.setData(data);

        // Desain Chart Modern
        lineChart.getDescription().setEnabled(false);
        lineChart.getLegend().setEnabled(true);
        lineChart.getAxisRight().setEnabled(false);
        lineChart.getXAxis().setEnabled(false);

        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.parseColor("#EEEEEE"));

        lineChart.animateX(1000);
        lineChart.invalidate();
    }
}