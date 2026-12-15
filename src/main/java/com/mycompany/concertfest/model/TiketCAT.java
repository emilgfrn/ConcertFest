package com.mycompany.concertfest.model;

public class TiketCAT extends TiketKonser implements DapatDisimpan {
    private static final long serialVersionUID = 1L;

    private String nomorTribun;

    public TiketCAT(String kodeTiket, String namaKonser, double hargaDasar, String nomorTribun) {
        super(kodeTiket, namaKonser, hargaDasar);
        if (nomorTribun == null || nomorTribun.isBlank()) {
            throw new IllegalArgumentException("Nomor tribun CAT tidak boleh kosong.");
        }
        this.nomorTribun = nomorTribun.trim();
    }

    @Override
    public String getInfoTeks() {
        return String.format("[CAT]      Kode: %-12s | %-28s | Tribun: %-7s | Rp %,10.0f",
                getKodeTiket(), getNamaKonser(), this.nomorTribun, getHargaDasar());
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.printf(" | Tribun: %s%n", this.nomorTribun);
    }

    @Override
    public void hitungBiayaLayanan() {
        double biaya = getHargaDasar() * 0.03;
        System.out.printf("-> Biaya Layanan CAT (3%%): Rp %,.2f%n", biaya);
    }

    @Override
    public void simpanKeWallet() {
        System.out.println("-> [WALLET CAT] Tiket CAT " + getKodeTiket() + " berhasil disimpan ke Wallet.");
    }
}