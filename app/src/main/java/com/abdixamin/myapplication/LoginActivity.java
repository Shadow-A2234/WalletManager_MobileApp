package com.abdixamin.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword;
    private MaterialButton btnLogin; // Menggunakan MaterialButton sesuai layout
    private TextView tvToRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Cek Session: Jika sudah login, langsung ke MainActivity
        SharedPreferences pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE);
        if (pref.getBoolean("is_logged_in", false)) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        // 2. Inisialisasi View
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvToRegister = findViewById(R.id.tvToRegister);

        // 3. Navigasi ke Halaman Register dengan Animasi
        tvToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // 4. Logika Tombol Login
        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Username dan Password tidak boleh kosong", Toast.LENGTH_SHORT).show();
            } else {
                prosesLogin(user, pass);
            }
        });
    }

    private void prosesLogin(String user, String pass) {
        // Feedback visual saat memproses
        btnLogin.setEnabled(false);
        btnLogin.setText("Memverifikasi...");

        BaseApi api = RetrofitClient.getClient().create(BaseApi.class);
        api.loginUser(user, pass).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Masuk");

                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().getStatus().equals("success")) {
                        // Simpan Session User secara permanen
                        int userId = response.body().getUserId();
                        SharedPreferences pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE);
                        SharedPreferences.Editor editor = pref.edit();
                        editor.putInt("user_id", userId);
                        editor.putBoolean("is_logged_in", true);
                        editor.apply();

                        Toast.makeText(LoginActivity.this, "Selamat datang kembali!", Toast.LENGTH_SHORT).show();

                        // Pindah ke Dashboard & Hapus Stack Activity sebelumnya
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Masuk");
                Toast.makeText(LoginActivity.this, "Masalah koneksi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}