package com.mycompany.concertfest.model;

public class TiketVIP extends TiketKonser implements DapatDirefund, DapatDisimpan {
    private static final long serialVersionUID = 1L;

    private String nomorKursi;
    private String bonusBenefit;

    public TiketVIP(String kodeTiket, String namaKonser, double hargaDasar,
            String nomorKursi, String bonusBenefit) {
        super(kodeTiket, namaKonser, hargaDasar);
        if (nomorKursi == null || nomorKursi.isBlank()) {
            throw new IllegalArgumentException("Nomor kursi VIP tidak boleh kosong.");
        }
        if (bonusBenefit == null || bonusBenefit.isBlank()) {
            throw new IllegalArgumentException("Bonus benefit VIP tidak boleh kosong.");
        }
        this.nomorKursi = nomorKursi.trim();
        this.bonusBenefit = bonusBenefit.trim();
    }

    @Override
    public String getInfoTeks() {
        return String.format("[VIP]      Kode: %-12s | %-28s | Kursi: %-8s | Rp %,10.0f",
                getKodeTiket(), getNamaKonser(), this.nomorKursi, getHargaDasar());
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.printf(" | Kursi: %-8s | Benefit: %s%n", this.nomorKursi, this.bonusBenefit);
    }

    @Override
    public void cetakTiketFisik() {
        System.out.println("-> Mencetak gelang VIP eksklusif dan lanyard khusus.");
    }

    @Override
    public void hitungBiayaLayanan() {
        double biaya = getHargaDasar() * 0.10;
        System.out.printf("-> Biaya Layanan VIP (10%%): Rp %,.2f%n", biaya);
    }

    @Override
    public void ajukanRefund(String alasan) {
        System.out.println("-> [REFUND VIP] Pengajuan refund tiket " + getKodeTiket() + " diproses. Alasan: " + alasan);
    }

    @Override
    public void simpanKeWallet() {
        System.out.println("-> [WALLET VIP] Tiket VIP " + getKodeTiket() + " berhasil disimpan ke Wallet.");
    }
}