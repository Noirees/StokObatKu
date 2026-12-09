package com.example.stokobatku;

import android.content.Context;

import com.android.volley.NetworkResponse;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.Locale;

public class ApiHelper {
    private static RequestQueue queue;

    public static synchronized RequestQueue queue(Context context) {
        if (queue == null) {
            queue = Volley.newRequestQueue(context.getApplicationContext());
        }
        return queue;
    }

    // Mengambil pesan dari JSON server (mis. validasi 422), atau pesan umum jika gagal konek
    public static String pesanError(VolleyError error) {
        NetworkResponse r = error.networkResponse;
        if (r != null && r.data != null) {
            try {
                JSONObject j = new JSONObject(new String(r.data, StandardCharsets.UTF_8));
                String m = j.optString("message", "");
                if (!m.isEmpty()) return m;
            } catch (Exception ignored) { }
            return "Server error (HTTP " + r.statusCode + ")";
        }
        return "Tidak dapat terhubung ke server. Periksa BASE_URL, Apache, dan jaringan.";
    }

    public static String rupiah(int nilai) {
        return "Rp " + NumberFormat.getInstance(new Locale("id", "ID")).format(nilai);
    }
}
