package com.mycompany.concertfest;

public class TiketVIP extends TiketKonser implements DapatDirefund, DapatDisimpan {
    private String nomorKursi;
    private String bonusMerch;

    public TiketVIP(String kodeTiket, String namaKonser, double hargaDasar, String nomorKursi, String bonusMerch) throws Exception {
        super(kodeTiket, namaKonser, hargaDasar);
        if (nomorKursi == null || nomorKursi.trim().isEmpty()) {
            throw new Exception("Nomor kursi VIP wajib diisi!");
        }
        this.nomorKursi = nomorKursi;
        this.bonusMerch = bonusMerch;
    }

    @Override
    public void tampilkanInfo() {
        System.out.print("[ V I P    ] ");
        super.tampilkanInfo();
        System.out.printf(" | Kursi: %-4s | Benefit: %s%n", this.nomorKursi, this.bonusMerch);
    }

    @Override
    public void cetakTiketFisik() {
        System.out.println("-> Wristband VIP dicetak + Pengambilan/Klaim benefit '" + this.bonusMerch + "' di Desk Khusus VIP.");
    }

    @Override
    public void hitungBiayaLayanan() {
        System.out.println("Layanan VIP: Rp 50.000 (Termasuk Fast Track & VIP Lounge)");
    }

    @Override
    public void ajukanRefund(String alasan) {
        System.out.println("Refund Tiket VIP BERHASIL disetujui 100% full amount. Alasan: " + alasan);
    }

    @Override
    public void simpanKeWallet() {
        System.out.println("Tiket VIP berhasil disimpan ke Wallet.");
    }
    
    @Override
    public String getInfoTeks() {
        return String.format("[ V I P    ] Kode: %-12s | Konser: %-30s | Harga: Rp %,10.0f | Kursi: %-6s | Benefit: %s",
            getKodeTiket(), getNamaKonser(), getHargaDasar(), this.nomorKursi, this.bonusMerch);
    }
}