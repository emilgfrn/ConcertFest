package com.mycompany.concertfest;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class TiketKonser implements Serializable {
    private static final long serialVersionUID = 1L;

    private String kodeTiket;
    private String namaKonser;
    private double hargaDasar;

    protected String jenisEvent = "Konser Musik";
    protected LocalDate tanggalKonser;
    protected String deskripsi = "-";
    protected boolean tersedia = true;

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

    public String getJenisEvent() {
        return (jenisEvent == null) ? "Konser Musik" : jenisEvent;
    }

    public void setJenisEvent(String jenisEvent) {
        this.jenisEvent = jenisEvent;
    }

    public LocalDate getTanggalKonser() {
        return tanggalKonser;
    }

    public void setTanggalKonser(LocalDate tanggalKonser) {
        this.tanggalKonser = tanggalKonser;
    }

    public String getDeskripsi() {
        return (deskripsi == null || deskripsi.isBlank()) ? "-" : deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public boolean isTersedia() {
        return tersedia;
    }

    public void setTersedia(boolean tersedia) {
        this.tersedia = tersedia;
    }

    public void tampilkanInfo() {
        System.out.printf("Kode: %-12s | Konser: %-30s | Harga: Rp %,10.2f", this.kodeTiket, this.namaKonser, this.hargaDasar);
    }

    public String getInfoTeks() {
        return String.format("Kode: %-12s | Konser: %-30s | Harga: Rp %,10.0f",
                this.kodeTiket, this.namaKonser, this.hargaDasar);
    }

    public String getDetailLengkap() {
        String tgl = (tanggalKonser != null) ? tanggalKonser.toString() : "-";
        String status = tersedia ? "Tersedia untuk dijual" : "Sold Out / Tidak Tersedia";
        return getInfoTeks()
                + "\nJenis Event    : " + getJenisEvent()
                + "\nTanggal Konser : " + tgl
                + "\nStatus Tiket   : " + status
                + "\nDeskripsi      : " + getDeskripsi();
    }

    public void cetakTiketFisik() {
        System.out.println("-> Mencetak tiket standar di gate masuk.");
    }

    public abstract void hitungBiayaLayanan();
}