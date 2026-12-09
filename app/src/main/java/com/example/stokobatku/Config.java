package com.example.stokobatku;

public class Config {
    // Emulator Android Studio: 10.0.2.2
    // HP fisik: ganti dengan IP laptop, contoh http://192.168.1.5/stokobatku_api/
    public static final String BASE_URL = "http://192.168.1.5/stokobatku_api/";

    public static final String URL_TAMPIL = BASE_URL + "tampil_obat.php";
    public static final String URL_TAMBAH = BASE_URL + "tambah_obat.php";
    public static final String URL_UPDATE = BASE_URL + "update_obat.php";
    public static final String URL_HAPUS  = BASE_URL + "hapus_obat.php";

    // Stok <= nilai ini dianggap menipis
    public static final int BATAS_STOK_MENIPIS = 10;

    public static final int MAKS_HARGA = 10000000;
    public static final int MAKS_STOK = 1000000;
}
