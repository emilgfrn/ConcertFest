package com.mycompany.concertfest.model;

import java.io.Serializable;

public class Pelanggan implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String POLA_ID = "\\d{3,10}";
    public static final String POLA_EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    private static final int PANJANG_MINIMAL_NAMA = 3;

    private String idPelanggan;
    private String nama;
    private String email;

    public Pelanggan(String idPelanggan, String nama) {
        validasiIdDanNama(idPelanggan, nama);
        this.idPelanggan = idPelanggan.trim();
        this.nama = nama.trim();
        this.email = "-";
    }

    public Pelanggan(String idPelanggan, String nama, String email) {
        validasiIdDanNama(idPelanggan, nama);
        if (email == null || !email.trim().matches(POLA_EMAIL)) {
            throw new IllegalArgumentException("Format email tidak valid (contoh: nama@domain.com).");
        }
        this.idPelanggan = idPelanggan.trim();
        this.nama = nama.trim();
        this.email = email.trim();
    }

    private void validasiIdDanNama(String idPelanggan, String nama) {
        if (idPelanggan == null || !idPelanggan.trim().matches(POLA_ID)) {
            throw new IllegalArgumentException("ID Pelanggan harus terdiri dari 3-10 digit angka.");
        }
        if (nama == null || nama.trim().length() < PANJANG_MINIMAL_NAMA) {
            throw new IllegalArgumentException("Nama minimal " + PANJANG_MINIMAL_NAMA + " karakter.");
        }
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public String getNama() {
        return nama;
    }

    public String getEmail() {
        return (email == null || email.isBlank()) ? "-" : email;
    }
}