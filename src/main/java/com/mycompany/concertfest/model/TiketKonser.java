package com.mycompany.concertfest.model;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class TiketKonser implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final double HARGA_MINIMAL = 50000;
    public static final double HARGA_MAKSIMAL = 50000000;
    public static final String POLA_KODE_TIKET = "^[A-Za-z0-9-]{4,20}$";
    public static final int PANJANG_MINIMAL_KONSER = 3;

    private String kodeTiket;
    private String namaKonser;
    private double hargaDasar;

    protected String jenisEvent = "Konser Musik";
    protected LocalDate tanggalKonser;
    protected String deskripsi = "-";
    protected boolean tersedia = true;

    public static int totalTiketTerjual = 0;

    public TiketKonser(String kodeTiket, String namaKonser, double hargaDasar) {
        if (kodeTiket == null || !kodeTiket.trim().matches(POLA_KODE_TIKET)) {
            throw new IllegalArgumentException("Kode tiket harus 4-20 karakter (huruf, angka, atau '-').");
        }
        if (namaKonser == null || namaKonser.trim().length() < PANJANG_MINIMAL_KONSER) {
            throw new IllegalArgumentException(
                    "Nama konser minimal terdiri dari " + PANJANG_MINIMAL_KONSER + " karakter.");
        }
        if (hargaDasar < HARGA_MINIMAL || hargaDasar > HARGA_MAKSIMAL) {
            throw new IllegalArgumentException(
                    "Harga tiket harus berada di antara Rp 50.000 dan Rp 50.000.000.");
        }
        this.kodeTiket = kodeTiket.trim();
        this.namaKonser = namaKonser.trim();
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
        System.out.printf("Kode: %-12s | Konser: %-30s | Harga: Rp %,10.2f",
                this.kodeTiket, this.namaKonser, this.hargaDasar);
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