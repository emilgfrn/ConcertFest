package com.mycompany.concertfest;

import java.io.Serializable;

public abstract class TiketKonser implements Serializable {
    private static final long serialVersionUID = 1L;

    private String kodeTiket;
    private String namaKonser;
    private double hargaDasar;

    public static int totalTiketTerjual = 0;

    public TiketKonser(String kodeTiket, String namaKonser, double hargaDasar) throws Exception {
        if (hargaDasar <= 0) {
            throw new Exception("Harga tiket harus lebih dari Rp 0!");
        }
        if (kodeTiket == null || kodeTiket.trim().isEmpty()) {
            throw new Exception("Kode tiket tidak boleh kosong!");
        }
        this.kodeTiket = kodeTiket;
        this.namaKonser = namaKonser;
        this.hargaDasar = hargaDasar;
        totalTiketTerjual++;
    }

    public String getKodeTiket() { 
        return this.kodeTiket; 
    }
    
    public void setKodeTiket(String kodeTiket) { 
        this.kodeTiket = kodeTiket; 
    }

    public String getNamaKonser() { 
        return this.namaKonser; 
    }
    
    public void setNamaKonser(String namaKonser) { 
        this.namaKonser = namaKonser; 
    }

    public double getHargaDasar() { 
        return this.hargaDasar; 
    }
    
    public void setHargaDasar(double hargaDasar) { 
        this.hargaDasar = hargaDasar; 
    }

    public void tampilkanInfo() {
        System.out.printf("Kode: %-12s | Konser: %-30s | Harga: Rp %,10.2f", this.kodeTiket, this.namaKonser, this.hargaDasar);
    }

    public void cetakTiketFisik() {
        System.out.println("-> Mencetak tiket standar di gate masuk.");
    }

    public abstract void hitungBiayaLayanan();
    
    public String getInfoTeks() {
    return String.format("Kode: %-12s | Konser: %-30s | Harga: Rp %,10.0f",
            this.kodeTiket, this.namaKonser, this.hargaDasar);
    }
}