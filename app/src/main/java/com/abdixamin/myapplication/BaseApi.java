package com.abdixamin.myapplication;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface BaseApi {

    @FormUrlEncoded
    @POST("register.php")
    Call<UserResponse> registerUser(
            @Field("nama") String nama,
            @Field("username") String username,
            @Field("password") String password
    );

    @FormUrlEncoded
    @POST("login.php")
    Call<UserResponse> loginUser(
            @Field("username") String username,
            @Field("password") String password
    );

    @Multipart
    @POST("tambah_transaksi.php")
    Call<UserResponse> tambahTransaksi(
            @Part("user_id") RequestBody userId,
            @Part("tipe") RequestBody tipe,
            @Part("nominal") RequestBody nominal,
            @Part("kategori") RequestBody kategori,
            @Part("catatan") RequestBody catatan,
            @Part MultipartBody.Part foto
    );

    @GET("get_status_budget.php")
    Call<UserResponse> getStatusBudget(@Query("user_id") int userId);

    @GET("get_transaksi.php")
    Call<UserResponse> getRiwayat(@Query("user_id") int userId);

    @FormUrlEncoded
    @POST("simpan_target.php")
    Call<UserResponse> simpanTarget(
            @Field("user_id") int userId,
            @Field("nominal") int nominal
    );

    @FormUrlEncoded
    @POST("hapus_transaksi.php")
    Call<UserResponse> hapusTransaksi(@Field("id_transaksi") int id);

    // POINT (f): Edit Data - Gunakan satu saja yang paling fleksibel
    // Jika Anda ingin mendukung update teks saja tanpa foto (biar simpel), gunakan ini:
    @FormUrlEncoded
    @POST("update_transaksi.php")
    Call<UserResponse> updateTransaksi(
            @Field("id_transaksi") int id,
            @Field("nominal") int nominal,
            @Field("catatan") String catatan
    );
}