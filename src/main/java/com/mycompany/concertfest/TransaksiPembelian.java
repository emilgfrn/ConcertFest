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
    }
}