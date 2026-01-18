package com.abdixamin.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TargetActivity extends AppCompatActivity {

    private CardView cardSetBudget, cardAddGoal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_target);

        // Inisialisasi View
        cardSetBudget = findViewById(R.id.cardSetBudget);
        cardAddGoal = findViewById(R.id.cardAddGoal);

        // 1. Klik Kartu Budget Bulanan -> Muncul Bottom Sheet Modern
        cardSetBudget.setOnClickListener(v -> showBottomSheetBudget());

        // 2. Klik Kartu Tabungan Impian
        cardAddGoal.setOnClickListener(v -> {
            Toast.makeText(this, "Fitur Tabungan Impian akan segera hadir!", Toast.LENGTH_SHORT).show();
        });
    }

    private void showBottomSheetBudget() {
        // Menggunakan BottomSheetDialog agar tampilan muncul dari bawah (seperti aplikasi bank modern)
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        bottomSheetDialog.setContentView(R.layout.dialog_set_target);

        // Inisialisasi komponen di dalam dialog
        TextInputEditText etTarget = bottomSheetDialog.findViewById(R.id.etTargetNominal);
        Button btnSimpan = bottomSheetDialog.findViewById(R.id.btnSimpanTarget);
        Button btnBatal = bottomSheetDialog.findViewById(R.id.btnBatal);

        if (btnSimpan != null) {
            btnSimpan.setOnClickListener(v -> {
                String val = etTarget.getText().toString().trim();
                if (!val.isEmpty()) {
                    simpanTargetKeServer(Integer.parseInt(val));
                    bottomSheetDialog.dismiss();
                } else {
                    etTarget.setError("Masukkan nominal budget!");
                }
            });
        }

        if (btnBatal != null) {
            btnBatal.setOnClickListener(v -> bottomSheetDialog.dismiss());
        }

        bottomSheetDialog.show();
    }

    private void simpanTargetKeServer(int nominal) {
        // Ambil ID User dari session
        SharedPreferences pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE);
        int userId = pref.getInt("user_id", 0);

        if (userId == 0) {
            Toast.makeText(this, "Sesi habis, silakan login ulang", Toast.LENGTH_SHORT).show();
            return;
        }

        // Panggil API
        BaseApi api = RetrofitClient.getClient().create(BaseApi.class);
        api.simpanTarget(userId, nominal).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().getStatus().equals("success")) {
                        Toast.makeText(TargetActivity.this, "Target Budget Berhasil Disimpan!", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(TargetActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                Toast.makeText(TargetActivity.this, "Koneksi Gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        // Kembali ke MainActivity
        finish();
    }
}