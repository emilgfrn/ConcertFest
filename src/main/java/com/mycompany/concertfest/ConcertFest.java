import java.util.InputMismatchException;
import java.util.Scanner;

public class ConcertFest {

    public static void prosesSimulasiCheckIn(TiketKonser item, Scanner scanner) {
        System.out.println("\n--- PROSES SIMULASI CHECK-IN TIKET ---");
        item.tampilkanInfo();     
        item.cetakTiketFisik();  
        item.hitungBiayaLayanan();

        if (item instanceof DapatDirefund) {
            DapatDirefund tiketRefund = (DapatDirefund) item;
            System.out.print("\nApakah Anda ingin mengajukan Refund tiket ini? (y/n): ");
            String jawab = scanner.nextLine();
            if (jawab.equalsIgnoreCase("y")) {
                System.out.print("Masukkan Alasan Refund: ");
                String alasan = scanner.nextLine();
                tiketRefund.ajukanRefund(alasan);
            }
        }

        if (item instanceof DapatDisimpan) {
            DapatDisimpan tiketSimpan = (DapatDisimpan) item;
            tiketSimpan.simpanKeWallet();
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        SistemKonser sistemKonser = new SistemKonser("ConcertFest Ticketing System");
        sistemKonser.bukaSistem();
        
        boolean isRunning = true;

        try {
            sistemKonser.tambahTiket(new TiketVIP("TKT-IU-VIP", "IU HEREH World Tour", 3800000, "VIP-12", "Soundcheck Pass + Official Photocard"));
            sistemKonser.tambahTiket(new TiketFestival("TKT-BM-FEST", "Bruno Mars Live in Concert", 1750000, "Festival B (Standing Ground)"));
            sistemKonser.tambahTiket(new TiketCAT("TKT-CP-CAT3", "Coldplay Music of the Spheres", 1250000, "CAT 3 (Numbered Seating)"));
            sistemKonser.tambahTiket(new TiketCAT("TKT-SO7-CAT1", "Sheila on 7 Tunggu Aku Di", 450000, "CAT 1 (Tribun Lower Deck)"));

            sistemKonser.tambahPelanggan(new Pelanggan("007", "M. Emil Ghufron"));
            sistemKonser.tambahPelanggan(new Pelanggan("023", "Pham Hanni"));
            sistemKonser.tambahPelanggan(new Pelanggan("024", "Kim Minji"));
        } catch (Exception e) {
            System.out.println("Gagal inisialisasi data awal: " + e.getMessage());
        }

        System.out.println("==================================================");
        System.out.println("         SISTEM MANAJEMEN TIKET KONSER MUSIK      ");
        System.out.println("==================================================");

        while (isRunning) {
            System.out.println("\nMenu Utama:");
            System.out.println("1. Tambah Tiket Baru");
            System.out.println("2. Lihat Daftar Tiket Terjual");
            System.out.println("3. Cari Tiket");
            System.out.println("4. Manajemen Pelanggan");
            System.out.println("5. Transaksi Pembelian Tiket");
            System.out.println("6. Simulasi Check-In Gate");
            System.out.println("7. Keluar");
            System.out.print("Pilih Menu: 1-7: ");

            try {
                int pilihan = scanner.nextInt();
                scanner.nextLine();

                switch (pilihan) {
                    case 1 -> {
                        System.out.println("\nPilih Kategori Tiket:");
                        System.out.println("1. Tiket VIP (Seating + Benefit)");
                        System.out.println("2. Tiket Festival (Standing)");
                        System.out.println("3. Tiket CAT / Tribun (Seating Standar)");
                        System.out.print("Pilihan (1/2/3): ");
                        int kat = scanner.nextInt();
                        scanner.nextLine();

                        System.out.print("Masukkan Kode Tiket    : ");
                        String kode = scanner.nextLine();
                        System.out.print("Masukkan Nama Konser   : ");
                        String nama = scanner.nextLine();
                        System.out.print("Masukkan Harga Tiket   : ");
                        double harga = scanner.nextDouble();
                        scanner.nextLine();

                        if (kat == 1) {
                            System.out.print("Masukkan Nomor Kursi   : ");
                            String kursi = scanner.nextLine();
                            System.out.print("Masukkan Bonus Benefit : ");
                            String bonus = scanner.nextLine();
                            sistemKonser.tambahTiket(new TiketVIP(kode, nama, harga, kursi, bonus));
                        } else if (kat == 2) {
                            System.out.print("Masukkan Zona Berdiri  : ");
                            String zona = scanner.nextLine();
                            sistemKonser.tambahTiket(new TiketFestival(kode, nama, harga, zona));
                        } else if (kat == 3) {
                            System.out.print("Masukkan Nomor Tribun  : ");
                            String tribun = scanner.nextLine();
                            sistemKonser.tambahTiket(new TiketCAT(kode, nama, harga, tribun));
                        } else {
                            System.out.println("Kategori tiket tidak valid!");
                        }
                    }

                    case 2 -> {
                        System.out.println("\n--- DAFTAR TIKET KONSER ---");
                        sistemKonser.lihatSemuaTiket();
                    }

                    case 3 -> {
                        System.out.println("\n-- Fitur Cari Tiket --");
                        System.out.print("Masukkan Kode / Nama Konser: ");
                        String kataKunci = scanner.nextLine();

                        try {
                            sistemKonser.cariTiket(kataKunci);
                        } catch (TiketTidakDitemukanException e) {
                            System.out.println("Peringatan: " + e.getMessage());
                        }
                    }

                    case 4 -> {
                        System.out.println("\n- Kelola Data Pelanggan ");
                        System.out.println("1. Tambah Pelanggan Baru");
                        System.out.println("2. Cari Pelanggan via ID");
                        System.out.println("3. Lihat Semua Pelanggan");
                        System.out.print("Pilih: ");
                        int menuA = scanner.nextInt();
                        scanner.nextLine();

                        if (menuA == 1) {
                            System.out.print("Masukkan ID Pelanggan: ");
                            String id = scanner.nextLine();
                            System.out.print("Masukkan Nama Pelanggan: ");
                            String nama = scanner.nextLine();
                            sistemKonser.tambahPelanggan(new Pelanggan(id, nama));
                        } else if (menuA == 2) {
                            System.out.print("ID Pelanggan yg dicari: ");
                            sistemKonser.cariPelanggan(scanner.nextLine());
                        } else if (menuA == 3) {
                            sistemKonser.lihatSemuaPelanggan();
                        } else {
                            System.out.println("Pilihan menu pelanggan tidak valid!");
                        }
                    }

                    case 5 -> {
                        System.out.println("\n-- Transaksi Pembelian Tiket --");
                        System.out.print("Masukkan ID Pelanggan Pembeli: ");
                        String inputId = scanner.nextLine();
                        Pelanggan pembeli = sistemKonser.getPelanggan(inputId);

                        if (pembeli == null) {
                            System.out.println("Gagal: Pelanggan belum terdaftar di sistem!");
                        } else if (sistemKonser.getJumlahTiket() == 0) {
                            System.out.println("Gagal: Belum ada tiket yang tersedia untuk dibeli.");
                        } else {
                            sistemKonser.lihatSemuaTiket();
                            System.out.print("Pilih Nomor Urut Tiket yg ingin dibeli: ");
                            int noTiket = scanner.nextInt() - 1;
                            scanner.nextLine();

                            if (noTiket >= 0 && noTiket < sistemKonser.getJumlahTiket()) {
                                TiketKonser itemTiket = sistemKonser.getTiketInt(noTiket);
                                TransaksiPembelian.prosesBeli(pembeli, itemTiket);
                            } else {
                                System.out.println("Nomor tiket tidak valid!");
                            }
                        }
                    }

                    case 6 -> {
                        System.out.println("\n--------- SIMULASI CHECK-IN ---------");
                        if (sistemKonser.getJumlahTiket() == 0) {
                            System.out.println("Belum ada tiket untuk di-check-in!");
                        } else {
                            System.out.print("Masukkan Nomor Urut Tiket (1-" + sistemKonser.getJumlahTiket() + "): ");
                            int idx = scanner.nextInt() - 1;
                            scanner.nextLine();

                            if (idx >= 0 && idx < sistemKonser.getJumlahTiket()) {
                                prosesSimulasiCheckIn(sistemKonser.getTiketInt(idx), scanner); 
                            } else {
                                System.out.println("Nomor tiket tidak valid!");
                            }
                        }
                    }

                    case 7 -> {
                        System.out.println("Terima kasih telah menggunakan Sistem ConcertFest!");
                        isRunning = false;
                    }

                    default -> System.out.println("Pilihan tidak valid.");
                }
            } catch (InputMismatchException e) {
                System.out.println("\n[ERROR] Format input tidak valid! Harap masukkan angka.");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("\n[ERROR SYSTEM] Terjadi kesalahan: " + e.getMessage());
            }
        }
        scanner.close();
    }
}