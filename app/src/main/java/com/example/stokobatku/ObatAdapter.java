package com.example.stokobatku;

import android.app.AlertDialog;
import android.content.Context;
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
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ObatAdapter extends RecyclerView.Adapter<ObatAdapter.ObatViewHolder> {

    private final Context context;
    private final List<Obat> obatList;
    private final Runnable onDataBerubah; // dipanggil setelah hapus berhasil (muat ulang daftar)

    public ObatAdapter(Context context, List<Obat> obatList, Runnable onDataBerubah) {
        this.context = context;
        this.obatList = obatList;
        this.onDataBerubah = onDataBerubah;
    }

    @NonNull
    @Override
    public ObatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_obat, parent, false);
        return new ObatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ObatViewHolder holder, int position) {
        Obat obat = obatList.get(position);

        holder.txtNamaObat.setText(obat.getNamaObat());
        holder.txtHarga.setText("Harga: " + ApiHelper.rupiah(obat.getHarga()));
        holder.txtStok.setText("Stok: " + obat.getStokTersedia());

        // Peringatan stok menipis / habis
        if (obat.getStokTersedia() == 0) {
            holder.cardObat.setBackgroundColor(Color.parseColor("#FDECEA"));
            holder.txtBadge.setText("\u26A0 STOK HABIS");
            holder.txtBadge.setTextColor(Color.parseColor("#B71C1C"));
            holder.txtBadge.setVisibility(View.VISIBLE);
        } else if (obat.isMenipis()) {
            holder.cardObat.setBackgroundColor(Color.parseColor("#FFF4E0"));
            holder.txtBadge.setText("\u26A0 Stok menipis, segera restock");
            holder.txtBadge.setTextColor(Color.parseColor("#E65100"));
            holder.txtBadge.setVisibility(View.VISIBLE);
        } else {
            holder.cardObat.setBackgroundColor(Color.parseColor("#EEEEEE"));
            holder.txtBadge.setVisibility(View.GONE);
        }

        // Foto kemasan
        if (obat.getFotoUrl() != null && !obat.getFotoUrl().isEmpty()) {
            Glide.with(context)
                    .load(obat.getFotoUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(holder.imgObat);
        } else {
            Glide.with(context).clear(holder.imgObat);
            holder.imgObat.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddEditActivity.class);
            intent.putExtra("id", obat.getId());
            intent.putExtra("nama_obat", obat.getNamaObat());
            intent.putExtra("harga", obat.getHarga());
            intent.putExtra("stok_tersedia", obat.getStokTersedia());
            intent.putExtra("foto_url", obat.getFotoUrl());
            context.startActivity(intent);
        });

        holder.btnHapus.setOnClickListener(v ->
                new AlertDialog.Builder(context)
                        .setTitle("Konfirmasi hapus")
                        .setMessage("Hapus \"" + obat.getNamaObat() + "\"?")
                        .setNegativeButton("Batal", null)
                        .setPositiveButton("Hapus", (d, w) -> hapusObat(obat.getId()))
                        .show());
    }

    private void hapusObat(int id) {
        StringRequest request = new StringRequest(Request.Method.POST, Config.URL_HAPUS,
                response -> {
                    Toast.makeText(context, "Obat berhasil dihapus", Toast.LENGTH_SHORT).show();
                    onDataBerubah.run();
                },
                error -> Toast.makeText(context,
                        "Hapus gagal: " + ApiHelper.pesanError(error), Toast.LENGTH_LONG).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> map = new HashMap<>();
                map.put("id", String.valueOf(id));
                return map;
            }
        };
        ApiHelper.queue(context).add(request);
    }

    @Override
    public int getItemCount() {
        return obatList.size();
    }

    public static class ObatViewHolder extends RecyclerView.ViewHolder {
        View cardObat;
        ImageView imgObat;
        TextView txtNamaObat, txtHarga, txtStok, txtBadge;
        Button btnEdit, btnHapus;

        public ObatViewHolder(@NonNull View itemView) {
            super(itemView);
            cardObat = itemView.findViewById(R.id.cardObat);
            imgObat = itemView.findViewById(R.id.imgObat);
            txtNamaObat = itemView.findViewById(R.id.txtNamaObat);
            txtHarga = itemView.findViewById(R.id.txtHarga);
            txtStok = itemView.findViewById(R.id.txtStok);
            txtBadge = itemView.findViewById(R.id.txtBadge);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnHapus = itemView.findViewById(R.id.btnHapus);
        }
    }
}
