package com.abdixamin.myapplication;

import android.content.Intent;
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

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etNama, etUsername, etPassword;
    private MaterialButton btnRegister;
    private TextView tvToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // 1. Inisialisasi View sesuai ID XML Modern
        etNama = findViewById(R.id.etNama);
        etUsername = findViewById(R.id.etUsernameReg);
        etPassword = findViewById(R.id.etPasswordReg);
        btnRegister = findViewById(R.id.btnRegister);
        tvToLogin = findViewById(R.id.tvToLogin);

        // 2. Navigasi Kembali ke Login dengan Animasi
        tvToLogin.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // 3. Logika Klik Register
        btnRegister.setOnClickListener(v -> {
            String nama = etNama.getText().toString().trim();
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (nama.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Harap lengkapi semua data!", Toast.LENGTH_SHORT).show();
            } else {
                simpanDataKeServer(nama, username, password);
            }
        });
    }

    private void simpanDataKeServer(String nama, String user, String pass) {
        // Efek Loading pada Tombol
        btnRegister.setEnabled(false);
        btnRegister.setText("Mendaftarkan...");

        BaseApi api = RetrofitClient.getClient().create(BaseApi.class);

        // Pastikan BaseApi.java Anda memiliki method: registerUser(String nama, String user, String pass)
        Call<UserResponse> call = api.registerUser(nama, user, pass);

        call.enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                btnRegister.setEnabled(true);
                btnRegister.setText("Daftar Sekarang");

                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().getStatus().equals("success")) {
                        Toast.makeText(RegisterActivity.this, "Pendaftaran Berhasil!", Toast.LENGTH_LONG).show();
                        finish();
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    } else {
                        Toast.makeText(RegisterActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                btnRegister.setEnabled(true);
                btnRegister.setText("Daftar Sekarang");
                Toast.makeText(RegisterActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}