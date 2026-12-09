package com.example.stokobatku;

public class Obat {
    private final int id;
    private final String namaObat;
    private final int harga;
    private final int stokTersedia;
    private final String fotoUrl;

    public Obat(int id, String namaObat, int harga, int stokTersedia, String fotoUrl) {
        this.id = id;
        this.namaObat = namaObat;
        this.harga = harga;
        this.stokTersedia = stokTersedia;
        this.fotoUrl = fotoUrl;
    }

    public int getId() { return id; }
    public String getNamaObat() { return namaObat; }
    public int getHarga() { return harga; }
    public int getStokTersedia() { return stokTersedia; }
    public String getFotoUrl() { return fotoUrl; }

    public boolean isMenipis() { return stokTersedia <= Config.BATAS_STOK_MENIPIS; }
}
