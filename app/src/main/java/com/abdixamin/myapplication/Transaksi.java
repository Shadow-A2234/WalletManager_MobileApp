package com.abdixamin.myapplication;

import com.google.gson.annotations.SerializedName;

public class Transaksi {
    // Menggunakan @SerializedName jika nama di database berbeda dengan variabel Java
    // Namun jika sudah sama, cukup deklarasikan variabelnya saja

    private int id;
    private String tipe;
    private int nominal;
    private String kategori;
    private String catatan;
    private String foto_struk;
    private String tanggal;

    // --- Getter (Fungsi untuk mengambil data) ---

    public int getId() {
        return id;
    }

    public String getTipe() {
        return tipe;
    }

    public int getNominal() {
        return nominal;
    }

    public String getKategori() {
        return kategori;
    }

    public String getCatatan() {
        return catatan;
    }

    public String getFotoStruk() {
        return foto_struk;
    }

    public String getTanggal() {
        return tanggal;
    }
}