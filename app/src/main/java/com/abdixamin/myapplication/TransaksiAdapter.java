package com.abdixamin.myapplication;

import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransaksiAdapter extends RecyclerView.Adapter<TransaksiAdapter.ViewHolder> {
    private List<Transaksi> listTransaksi;

    public TransaksiAdapter(List<Transaksi> listTransaksi) {
        this.listTransaksi = listTransaksi;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaksi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaksi t = listTransaksi.get(position);

        // Judul: Catatan atau Tipe
        String judulTampilan = (t.getCatatan() != null && !t.getCatatan().trim().isEmpty())
                ? t.getCatatan() : t.getTipe();
        holder.txtKategori.setText(judulTampilan);
        holder.txtTanggal.setText(t.getTanggal());

        // Warna Nominal
        if (t.getTipe().equalsIgnoreCase("pemasukan")) {
            holder.txtNominal.setText("+ Rp " + String.format("%,d", t.getNominal()));
            holder.txtNominal.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            holder.txtNominal.setText("- Rp " + String.format("%,d", t.getNominal()));
            holder.txtNominal.setTextColor(Color.parseColor("#C62828"));
        }

        // Thumbnail Foto
        if (t.getFotoStruk() != null && !t.getFotoStruk().isEmpty()) {
            String url = "http://10.0.2.2/api_keuangan/uploads/" + t.getFotoStruk();
            Glide.with(holder.itemView.getContext()).load(url).centerCrop().into(holder.imgStruk);
        } else {
            holder.imgStruk.setImageResource(android.R.drawable.ic_menu_camera);
        }

        // Klik Item untuk Detail
        holder.itemView.setOnClickListener(v -> {
            BottomSheetDialog dialog = new BottomSheetDialog(v.getContext());
            View sheetView = LayoutInflater.from(v.getContext()).inflate(R.layout.layout_detail_transaksi, null);

            TextView dKategori = sheetView.findViewById(R.id.detKategori);
            TextView dNominal = sheetView.findViewById(R.id.detNominal);
            TextView dCatatan = sheetView.findViewById(R.id.detCatatan);
            ImageView dFoto = sheetView.findViewById(R.id.detFoto);
            Button btnEdit = sheetView.findViewById(R.id.btnEditDetail);
            Button btnHapus = sheetView.findViewById(R.id.btnHapusDetail);

            dKategori.setText(t.getKategori());
            dNominal.setText("Rp " + String.format("%,d", t.getNominal()));
            dCatatan.setText(t.getCatatan());

            if (t.getFotoStruk() != null && !t.getFotoStruk().isEmpty()) {
                dFoto.setVisibility(View.VISIBLE);
                String url = "http://10.0.2.2/api_keuangan/uploads/" + t.getFotoStruk();
                Glide.with(v.getContext()).load(url).into(dFoto);
            }

            // --- FITUR HAPUS (POIN G) DENGAN ALERT DIALOG ---
            btnHapus.setOnClickListener(view -> {
                new AlertDialog.Builder(v.getContext())
                        .setTitle("Hapus Transaksi")
                        .setMessage("Apakah Anda yakin ingin menghapus data ini?")
                        .setIcon(android.R.drawable.ic_delete)
                        .setPositiveButton("Hapus", (dialogInterface, i) -> {
                            BaseApi api = RetrofitClient.getClient().create(BaseApi.class);
                            api.hapusTransaksi(t.getId()).enqueue(new Callback<UserResponse>() {
                                @Override
                                public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                                    if (response.isSuccessful()) {
                                        listTransaksi.remove(position);
                                        notifyItemRemoved(position);
                                        notifyItemRangeChanged(position, listTransaksi.size());
                                        dialog.dismiss();
                                        Toast.makeText(v.getContext(), "Terhapus", Toast.LENGTH_SHORT).show();

                                        // PENTING: Refresh Dashboard agar saldo berubah
                                        if (v.getContext() instanceof MainActivity) {
                                            ((MainActivity) v.getContext()).onResume();
                                        }
                                    }
                                }
                                @Override
                                public void onFailure(Call<UserResponse> call, Throwable t) {
                                    Toast.makeText(v.getContext(), "Gagal koneksi", Toast.LENGTH_SHORT).show();
                                }
                            });
                        })
                        .setNegativeButton("Batal", null)
                        .show();
            });

            // --- FITUR EDIT (POIN F) ---
            btnEdit.setOnClickListener(view -> {
                Intent intent = new Intent(v.getContext(), EditTransaksiActivity.class);
                intent.putExtra("TRANSAKSI_ID", t.getId());
                intent.putExtra("NOMINAL", t.getNominal());
                intent.putExtra("CATATAN", t.getCatatan());
                v.getContext().startActivity(intent);
                dialog.dismiss();
            });

            dialog.setContentView(sheetView);
            dialog.show();
        });
    }

    @Override
    public int getItemCount() { return listTransaksi.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtKategori, txtTanggal, txtNominal;
        ImageView imgStruk;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtKategori = itemView.findViewById(R.id.txtKategoriItem);
            txtTanggal = itemView.findViewById(R.id.txtTanggalItem);
            txtNominal = itemView.findViewById(R.id.txtNominalItem);
            imgStruk = itemView.findViewById(R.id.imgStrukItem);
        }
    }
}