package com.abdixamin.myapplication;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class UserResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("user_id") // Pastikan ini sesuai dengan key di PHP login
    private int userId;

    @SerializedName("total_saldo") // Pastikan ini sesuai dengan key di PHP dashboard
    private int totalSaldo;

    @SerializedName("target")
    private int target;


    @SerializedName("pemasukan") private int pemasukan;

    @SerializedName("pengeluaran")
    private int pengeluaran;

    @SerializedName("data")
    private List<Transaksi> data;

    // Getter untuk Login (Menghilangkan error getUserId)
    public int getUserId() { return userId; }

    // Getter untuk Dashboard (Mengatasi saldo 0)
    public int getTotalSaldo() { return totalSaldo; }

    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public int getTarget() { return target; }
    public int getPemasukan() { return pemasukan; }
    public int getPengeluaran() { return pengeluaran; }
    public List<Transaksi> getData() { return data; }
}