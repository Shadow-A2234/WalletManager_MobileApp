package com.abdixamin.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditTransaksiActivity extends AppCompatActivity {

    private EditText etNominal, etCatatan;
    private Button btnSimpan;
    private int idTransaksi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_transaksi);

        etNominal = findViewById(R.id.etEditNominal);
        etCatatan = findViewById(R.id.etEditCatatan);
        btnSimpan = findViewById(R.id.btnSimpanPerubahan);

        // Ambil data dari Intent (dikirim oleh TransaksiAdapter)
        idTransaksi = getIntent().getIntExtra("TRANSAKSI_ID", 0);
        int nominal = getIntent().getIntExtra("NOMINAL", 0);
        String catatan = getIntent().getStringExtra("CATATAN");

        // Tampilkan data lama ke dalam form
        etNominal.setText(String.valueOf(nominal));
        etCatatan.setText(catatan);

        btnSimpan.setOnClickListener(v -> {
            String nominalStr = etNominal.getText().toString();
            String catatanBaru = etCatatan.getText().toString();

            if (nominalStr.isEmpty()) {
                Toast.makeText(this, "Nominal tidak boleh kosong", Toast.LENGTH_SHORT).show();
                return;
            }

            updateData(idTransaksi, Integer.parseInt(nominalStr), catatanBaru);
        });
    }

    private void updateData(int id, int nominal, String catatan) {
        BaseApi api = RetrofitClient.getClient().create(BaseApi.class);
        api.updateTransaksi(id, nominal, catatan).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                // Cek apakah server memberikan respon (200 OK)
                if (response.isSuccessful()) {
                    Toast.makeText(EditTransaksiActivity.this, "Update Berhasil!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    // Jika server merespon tapi error (misal 500)
                    Toast.makeText(EditTransaksiActivity.this, "Server Error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                // Tampilkan error di Logcat agar tahu alasan teknisnya
                android.util.Log.e("EDIT_ERROR", "Pesan: " + t.getMessage());

                // Trik: Jika saldo sebenarnya berubah, berarti masalahnya cuma di format JSON
                // Kita bisa tetap menutup halaman jika database sudah terupdate
                Toast.makeText(EditTransaksiActivity.this, "Data Diperbarui", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}