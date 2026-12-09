package com.example.stokobatku;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerObat;
    private Button btnTambah;
    private TextView txtPeringatan, txtKosong;
    private final ArrayList<Obat> obatList = new ArrayList<>();
    private ObatAdapter adapter;
    private boolean dialogSudahTampil = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerObat = findViewById(R.id.recyclerObat);
        btnTambah = findViewById(R.id.btnTambah);
        txtPeringatan = findViewById(R.id.txtPeringatan);
        txtKosong = findViewById(R.id.txtKosong);

        recyclerObat.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ObatAdapter(this, obatList, this::muatObat);
        recyclerObat.setAdapter(adapter);

        btnTambah.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddEditActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        muatObat();
    }

    private void muatObat() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, Config.URL_TAMPIL, null,
                response -> {
                    try {
                        if (!response.optBoolean("success")) {
                            toast(response.optString("message", "Gagal memuat data"));
                            return;
                        }
                        JSONArray arr = response.getJSONArray("obat");
                        obatList.clear();
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.getJSONObject(i);
                            obatList.add(new Obat(
                                    o.getInt("id"),
                                    o.getString("nama_obat"),
                                    o.getInt("harga"),
                                    o.getInt("stok_tersedia"),
                                    o.optString("foto_url", "")));
                        }
                        adapter.notifyDataSetChanged();
                        txtKosong.setVisibility(obatList.isEmpty() ? View.VISIBLE : View.GONE);
                        perbaruiPeringatan();
                    } catch (Exception e) {
                        toast("Format JSON tidak sesuai: " + e.getMessage());
                    }
                },
                error -> toast("Gagal membaca data: " + ApiHelper.pesanError(error)));
        ApiHelper.queue(this).add(request);
    }

    // Fitur lanjutan: peringatan stok menipis
    private void perbaruiPeringatan() {
        StringBuilder daftar = new StringBuilder();
        int jumlah = 0;
        for (Obat o : obatList) {
            if (o.isMenipis()) {
                jumlah++;
                daftar.append("\u2022 ").append(o.getNamaObat())
                        .append(o.getStokTersedia() == 0 ? " (habis)" : " (sisa " + o.getStokTersedia() + ")")
                        .append("\n");
            }
        }
        if (jumlah == 0) {
            txtPeringatan.setVisibility(View.GONE);
            return;
        }
        txtPeringatan.setText("\u26A0 " + jumlah + " obat stok menipis/habis (batas "
                + Config.BATAS_STOK_MENIPIS + "). Segera restock!");
        txtPeringatan.setVisibility(View.VISIBLE);

        if (!dialogSudahTampil) { // dialog hanya sekali per pembukaan aplikasi
            dialogSudahTampil = true;
            new AlertDialog.Builder(this)
                    .setTitle("Peringatan stok menipis")
                    .setMessage(daftar.toString().trim())
                    .setPositiveButton("Mengerti", null)
                    .show();
        }
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }
}
