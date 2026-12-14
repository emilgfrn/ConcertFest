package com.mycompany.concertfest;

public class TiketFestival extends TiketKonser implements DapatDirefund {
    private String zonaBerdiri;

    public TiketFestival(String kodeTiket, String namaKonser, double hargaDasar, String zonaBerdiri) throws Exception {
        super(kodeTiket, namaKonser, hargaDasar);
        if (zonaBerdiri == null || zonaBerdiri.trim().isEmpty()) {
            throw new Exception("Zona berdiri Festival wajib diisi!");
        }
        this.zonaBerdiri = zonaBerdiri;
    }

    @Override
    public void tampilkanInfo() {
        System.out.print("[ FESTIVAL ] ");
        super.tampilkanInfo();
        System.out.printf(" | Zona: %s%n", this.zonaBerdiri);
    }

    @Override
    public void cetakTiketFisik() {
        System.out.println("-> Wristband Festival dicetak + Scan QR Code Gate Masuk.");
    }

    @Override
    public void hitungBiayaLayanan() {
        System.out.println("Layanan Festival: Rp 20.000");
    }

    @Override
    public void ajukanRefund(String alasan) {
        System.out.println("Refund Tiket Festival BERHASIL (Dipotong biaya admin 20%). Alasan: " + alasan);
    }
    
    @Override
    public String getInfoTeks() {
        return String.format("[ FESTIVAL ] Kode: %-12s | Konser: %-30s | Harga: Rp %,10.0f | Zona: %s",
            getKodeTiket(), getNamaKonser(), getHargaDasar(), this.zonaBerdiri);
}
}