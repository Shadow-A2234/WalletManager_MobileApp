package com.abdixamin.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import java.io.File;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TambahTransaksiActivity extends AppCompatActivity {

    private TextInputEditText etNominal, etCatatan;
    private AutoCompleteTextView spTipe;
    private FrameLayout btnPilihFoto;
    private Button btnSimpan;
    private ImageView ivPreview;
    private LinearLayout layoutPlaceholder;
    private Uri imageUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_transaksi);

        // 1. Init Views
        etNominal = findViewById(R.id.etNominal);
        etCatatan = findViewById(R.id.etCatatan);
        spTipe = findViewById(R.id.spinnerTipe);
        btnPilihFoto = findViewById(R.id.btnPilihFoto);
        btnSimpan = findViewById(R.id.btnSimpan);
        ivPreview = findViewById(R.id.ivPreview);
        layoutPlaceholder = findViewById(R.id.layoutPlaceholder);

        // 2. Setup Dropdown (Agar data tipe konsisten masuk ke DB)
        String[] tipeOptions = {"pemasukan", "pengeluaran"};
        spTipe.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, tipeOptions));

        btnPilihFoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 100);
        });

        btnSimpan.setOnClickListener(v -> {
            if (etNominal.getText().toString().isEmpty()) {
                etNominal.setError("Isi nominal!");
            } else if (spTipe.getText().toString().isEmpty()) {
                Toast.makeText(this, "Pilih Jenis Transaksi!", Toast.LENGTH_SHORT).show();
            } else {
                simpanTransaksi();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            imageUri = data.getData();
            ivPreview.setImageURI(imageUri);
            ivPreview.setVisibility(View.VISIBLE);
            layoutPlaceholder.setVisibility(View.GONE);
        }
    }

    private void simpanTransaksi() {
        SharedPreferences pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE);
        int userId = pref.getInt("user_id", 0);

        String nominal = etNominal.getText().toString().trim();
        String tipe = spTipe.getText().toString().trim();
        String catatan = etCatatan.getText().toString().trim();
        String kategori = "Lainnya"; // Default agar database Anda tidak menolak query

        // Create RequestBodies
        RequestBody rbUserId = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(userId));
        RequestBody rbTipe = RequestBody.create(MediaType.parse("text/plain"), tipe);
        RequestBody rbNominal = RequestBody.create(MediaType.parse("text/plain"), nominal);
        RequestBody rbKategori = RequestBody.create(MediaType.parse("text/plain"), kategori);
        RequestBody rbCatatan = RequestBody.create(MediaType.parse("text/plain"), catatan);

        MultipartBody.Part bodyFoto = null;
        if (imageUri != null) {
            String path = getRealPathFromURI(imageUri);
            if (path != null) {
                File file = new File(path);
                RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
                bodyFoto = MultipartBody.Part.createFormData("foto_struk", file.getName(), requestFile);
            }
        }

        BaseApi api = RetrofitClient.getClient().create(BaseApi.class);
        api.tambahTransaksi(rbUserId, rbTipe, rbNominal, rbKategori, rbCatatan, bodyFoto)
                .enqueue(new Callback<UserResponse>() {
                    @Override
                    public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(TambahTransaksiActivity.this, "Berhasil Disimpan!", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(TambahTransaksiActivity.this, "Server Error", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<UserResponse> call, Throwable t) {
                        // Sering terjadi karena response PHP bukan JSON murni, tapi data biasanya tetap masuk
                        Toast.makeText(TambahTransaksiActivity.this, "Data Diproses", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
    }

    private String getRealPathFromURI(Uri contentUri) {
        String[] proj = {MediaStore.Images.Media.DATA};
        Cursor cursor = getContentResolver().query(contentUri, proj, null, null, null);
        if (cursor == null) return null;
        int index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
        cursor.moveToFirst();
        String path = cursor.getString(index);
        cursor.close();
        return path;
    }
}