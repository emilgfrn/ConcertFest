package com.mycompany.concertfest.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransaksiPembelian {

    public static final String DEFAULT_FILE_LOG = "log_transaksi.txt";

    public static void prosesBeli(Pelanggan pelanggan, TiketKonser tiket) throws IOException {
        catatTransaksi(pelanggan, tiket, LocalDate.now(), DEFAULT_FILE_LOG);
    }

    public static String catatTransaksi(Pelanggan pelanggan, TiketKonser tiket,
            LocalDate tanggalBeli, String pathLog) throws IOException {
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

        try (FileWriter pipaTulis = new FileWriter(pathLog, true)) {
            String log = "[" + tanggalBeli + "] Pembeli: " + pelanggan.getNama()
                    + " (" + pelanggan.getIdPelanggan() + ") | Konser: " + tiket.getNamaKonser()
                    + " | Kode Tiket: " + tiket.getKodeTiket() + "\n";
            pipaTulis.write(log);
        }

        return struk.toString();
    }
}