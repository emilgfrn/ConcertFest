package com.mycompany.concertfest.model;

public class TiketFestival extends TiketKonser implements DapatDirefund, DapatDisimpan {
    private static final long serialVersionUID = 1L;

    private String zonaBerdiri;

    public TiketFestival(String kodeTiket, String namaKonser, double hargaDasar, String zonaBerdiri) {
        super(kodeTiket, namaKonser, hargaDasar);
        if (zonaBerdiri == null || zonaBerdiri.isBlank()) {
            throw new IllegalArgumentException("Zona berdiri Festival tidak boleh kosong.");
        }
        this.zonaBerdiri = zonaBerdiri.trim();
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Festival] Kode: %-12s | %-28s | Zona: %-9s | Rp %,10.0f",
                getKodeTiket(), getNamaKonser(), this.zonaBerdiri, getHargaDasar());
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.printf(" | Zona: %s%n", this.zonaBerdiri);
    }

    @Override
    public void cetakTiketFisik() {
        System.out.println("-> Mencetak wristband akses area Festival berdiri.");
    }

    @Override
    public void hitungBiayaLayanan() {
        double biaya = getHargaDasar() * 0.05;
        System.out.printf("-> Biaya Layanan Festival (5%%): Rp %,.2f%n", biaya);
    }

    @Override
    public void ajukanRefund(String alasan) {
        System.out.println("-> [REFUND FESTIVAL] Pengajuan refund tiket " + getKodeTiket() + " diproses. Alasan: " + alasan);
    }

    @Override
    public void simpanKeWallet() {
        System.out.println("-> [WALLET FESTIVAL] Tiket Festival " + getKodeTiket() + " berhasil disimpan ke Wallet.");
    }
}