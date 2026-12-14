package com.mycompany.concertfest;

import java.io.FileWriter;
import java.io.IOException;

public class TransaksiPembelian {
    public static void prosesBeli(Pelanggan pelanggan, TiketKonser tiket) {
        System.out.println("\nID Pelanggan: (" + pelanggan.getIdPelanggan() + ")");
        System.out.println("Konser: " + tiket.getNamaKonser());
        System.out.println("Status Transaksi: Berhasil dicatat di sistem.");
        System.out.println();
        System.out.println("\n================ STRUK TRANSAKSI ================");
        System.out.println("Pembeli : " + pelanggan.getNama());
        tiket.cetakTiketFisik();
        if (tiket instanceof DapatDirefund) {
            System.out.println("Status  : Tiket ini mendukung opsi pengajuan Refund.");
        }
        System.out.println("--------------------------------------------------");

        try (FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true)) {
            String log = "Pembeli: " + pelanggan.getNama() + " (" + pelanggan.getIdPelanggan() + ") | Konser: " + tiket.getNamaKonser() 
                    + " | Kode Tiket: " + tiket.getKodeTiket() + "\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log transaksi ke file. " + e.getMessage());
        }
    }
}