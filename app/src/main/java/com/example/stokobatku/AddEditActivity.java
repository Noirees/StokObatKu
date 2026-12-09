package com.example.stokobatku;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.exifinterface.media.ExifInterface;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.bumptech.glide.Glide;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddEditActivity extends AppCompatActivity {

    private static final int MAKS_SISI_FOTO = 1280; // px, agar file < 2 MB

    private EditText edtNamaObat, edtHarga, edtStok;
    private Button btnSimpan, btnAmbilFoto, btnPilihGambar;
    private ImageView imgPreview;
    private TextView txtJudul;

    private Uri selectedImageUri;   // satu jalur untuk kamera & galeri
    private Uri cameraImageUri;
    private ActivityResultLauncher<Uri> cameraLauncher;
    private ActivityResultLauncher<String> galleryLauncher;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private boolean isEdit = false;
    private int id = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        txtJudul = findViewById(R.id.txtJudul);
        imgPreview = findViewById(R.id.imgPreview);
        btnAmbilFoto = findViewById(R.id.btnAmbilFoto);
        btnPilihGambar = findViewById(R.id.btnPilihGambar);
        edtNamaObat = findViewById(R.id.edtNamaObat);
        edtHarga = findViewById(R.id.edtHarga);
        edtStok = findViewById(R.id.edtStok);
        btnSimpan = findViewById(R.id.btnSimpan);

        // Kamera (aplikasi kamera bawaan + FileProvider, tidak perlu permission CAMERA)
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success && cameraImageUri != null) {
                        selectedImageUri = cameraImageUri;
                        Glide.with(this).load(selectedImageUri).into(imgPreview);
                        toast("Foto berhasil diambil");
                    } else {
                        toast("Pengambilan foto dibatalkan");
                    }
                });

        // Galeri
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;
                        Glide.with(this).load(uri).into(imgPreview);
                    }
                });

        // Mode edit
        if (getIntent().hasExtra("id")) {
            isEdit = true;
            id = getIntent().getIntExtra("id", 0);
            txtJudul.setText("Edit Obat");
            edtNamaObat.setText(getIntent().getStringExtra("nama_obat"));
            edtHarga.setText(String.valueOf(getIntent().getIntExtra("harga", 0)));
            edtStok.setText(String.valueOf(getIntent().getIntExtra("stok_tersedia", 0)));
            btnSimpan.setText("Update");
            String fotoUrl = getIntent().getStringExtra("foto_url");
            if (fotoUrl != null && !fotoUrl.isEmpty()) {
                Glide.with(this).load(fotoUrl).into(imgPreview);
            }
        }

        btnAmbilFoto.setOnClickListener(v -> ambilFoto());
        btnPilihGambar.setOnClickListener(v -> galleryLauncher.launch("image/*"));
        btnSimpan.setOnClickListener(v -> {
            if (validasiInput()) simpan();
        });
    }

    private void ambilFoto() {
        try {
            File file = File.createTempFile("obat_", ".jpg", getCacheDir());
            cameraImageUri = FileProvider.getUriForFile(this, getPackageName() + ".provider", file);
            cameraLauncher.launch(cameraImageUri);
        } catch (Exception e) {
            toast("Kamera gagal dibuka: " + e.getMessage());
        }
    }

    // Fitur lanjutan: validasi input
    private boolean validasiInput() {
        String nama = edtNamaObat.getText().toString().trim();
        String harga = edtHarga.getText().toString().trim();
        String stok = edtStok.getText().toString().trim();

        if (nama.isEmpty()) {
            edtNamaObat.setError("Nama obat wajib diisi");
            edtNamaObat.requestFocus();
            return false;
        }
        if (nama.length() > 100) {
            edtNamaObat.setError("Maksimal 100 karakter");
            edtNamaObat.requestFocus();
            return false;
        }
        try {
            int h = Integer.parseInt(harga);
            if (h <= 0 || h > Config.MAKS_HARGA) {
                edtHarga.setError("Harga harus 1 - " + Config.MAKS_HARGA);
                edtHarga.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            edtHarga.setError("Harga wajib berupa angka");
            edtHarga.requestFocus();
            return false;
        }
        try {
            int s = Integer.parseInt(stok);
            if (s < 0 || s > Config.MAKS_STOK) {
                edtStok.setError("Stok harus 0 - " + Config.MAKS_STOK);
                edtStok.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            edtStok.setError("Stok wajib berupa angka");
            edtStok.requestFocus();
            return false;
        }
        return true;
    }

    private void simpan() {
        btnSimpan.setEnabled(false);
        final Uri uri = selectedImageUri;
        // Kompres foto di thread terpisah agar UI tidak macet
        executor.execute(() -> {
            byte[] foto = null;
            try {
                if (uri != null) foto = kompresGambar(uri);
            } catch (Exception e) {
                runOnUiThread(() -> {
                    toast("Foto gagal diproses: " + e.getMessage());
                    btnSimpan.setEnabled(true);
                });
                return;
            }
            final byte[] fotoFinal = foto;
            runOnUiThread(() -> kirim(fotoFinal));
        });
    }

    private void kirim(byte[] fotoBytes) {
        final String nama = edtNamaObat.getText().toString().trim();
        final String harga = edtHarga.getText().toString().trim();
        final String stok = edtStok.getText().toString().trim();
        String url = isEdit ? Config.URL_UPDATE : Config.URL_TAMBAH;

        VolleyMultipartRequest request = new VolleyMultipartRequest(Request.Method.POST, url,
                response -> {
                    String body = response.data == null ? "" : new String(response.data, StandardCharsets.UTF_8);
                    try {
                        JSONObject json = new JSONObject(body);
                        if (json.optBoolean("success")) {
                            toast(json.optString("message", "Data berhasil disimpan"));
                            finish();
                        } else {
                            toast(json.optString("message", "Gagal menyimpan"));
                            btnSimpan.setEnabled(true);
                        }
                    } catch (Exception e) {
                        toast("Respons server bukan JSON valid");
                        btnSimpan.setEnabled(true);
                    }
                },
                error -> {
                    toast("Gagal: " + ApiHelper.pesanError(error));
                    btnSimpan.setEnabled(true);
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                if (isEdit) p.put("id", String.valueOf(id));
                p.put("nama_obat", nama);
                p.put("harga", harga);
                p.put("stok_tersedia", stok);
                return p;
            }

            @Override
            protected Map<String, DataPart> getByteData() {
                Map<String, DataPart> p = new HashMap<>();
                if (fotoBytes != null) {   // edit tanpa foto baru: tidak kirim file
                    p.put("foto_kemasan", new DataPart("obat.jpg", fotoBytes, "image/jpeg"));
                }
                return p;
            }
        };
        // Timeout lebih longgar & tanpa retry otomatis agar data tidak tersimpan ganda
        request.setRetryPolicy(new DefaultRetryPolicy(30000, 0, 1f));
        ApiHelper.queue(this).add(request);
    }

    // Kecilkan + putar sesuai EXIF + kompres JPEG
    private byte[] kompresGambar(Uri uri) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IOException("File gambar tidak dapat dibuka");
            BitmapFactory.decodeStream(in, null, bounds);
        }
        int sample = 1;
        while (bounds.outWidth / (sample * 2) >= MAKS_SISI_FOTO
                && bounds.outHeight / (sample * 2) >= MAKS_SISI_FOTO) {
            sample *= 2;
        }
        BitmapFactory.Options opt = new BitmapFactory.Options();
        opt.inSampleSize = sample;
        Bitmap bmp;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            bmp = BitmapFactory.decodeStream(in, null, opt);
        }
        if (bmp == null) throw new IOException("Gambar tidak valid");

        int orientation = ExifInterface.ORIENTATION_NORMAL;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in != null) {
                orientation = new ExifInterface(in).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            }
        } catch (Exception ignored) { }

        Matrix m = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:  m.postRotate(90);  break;
            case ExifInterface.ORIENTATION_ROTATE_180: m.postRotate(180); break;
            case ExifInterface.ORIENTATION_ROTATE_270: m.postRotate(270); break;
            default: break;
        }
        float skala = Math.min(1f, (float) MAKS_SISI_FOTO / Math.max(bmp.getWidth(), bmp.getHeight()));
        m.postScale(skala, skala);
        Bitmap hasil = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        hasil.compress(Bitmap.CompressFormat.JPEG, 80, out);
        return out.toByteArray();
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
