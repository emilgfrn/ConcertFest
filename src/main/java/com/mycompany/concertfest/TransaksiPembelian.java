package com.mycompany.concertfest;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransaksiPembelian {

    public static void prosesBeli(Pelanggan pelanggan, TiketKonser tiket) {
        prosesBeliGUI(pelanggan, tiket, LocalDate.now());
    }

    public static String prosesBeliGUI(Pelanggan pelanggan, TiketKonser tiket, LocalDate tanggalBeli) {
        StringBuilder struk = new StringBuilder();
        struk.append("Pembeli : ").append(pelanggan.getNama()).append(" (").append(pelanggan.getIdPelanggan()).append(")\n");
        struk.append("Konser  : ").append(tiket.getNamaKonser()).append(" [").append(tiket.getKodeTiket()).append("]\n");
        struk.append("Harga   : Rp ").append(String.format("%,.0f", tiket.getHargaDasar())).append("\n");
        struk.append("Tanggal : ").append(tanggalBeli).append("\n");
        struk.append("Status  : Berhasil dicatat di sistem.\n");

        if (tiket instanceof DapatDirefund) {
            struk.append("Info    : Tiket ini mendukung opsi pengajuan Refund.\n");
        }
        if (tiket instanceof DapatDisimpan) {
            ((DapatDisimpan) tiket).simpanKeWallet();
            struk.append("Wallet  : Tiket berhasil disimpan ke Wallet.");
        }

        try (FileWriter pipaTulis = new FileWriter("log_transaksi.txt", true)) {
            String log = "[" + tanggalBeli + "] Pembeli: " + pelanggan.getNama()
                    + " (" + pelanggan.getIdPelanggan() + ") | Konser: " + tiket.getNamaKonser()
                    + " | Kode Tiket: " + tiket.getKodeTiket() + "\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis log_transaksi.txt: ").append(e.getMessage());
        }

        return struk.toString();
    }
}