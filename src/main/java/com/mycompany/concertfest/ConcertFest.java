import java.util.ArrayList;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Scanner;

public class ConcertFest {

    public static void cariTiket(String kataKunci, ArrayList<TiketKonser> daftar) throws TiketTidakDitemukanException {
        System.out.println("\n--- Hasil Pencarian Teks: \"" + kataKunci + "\" ---");
        boolean ditemukan = false;
        for (TiketKonser tiket : daftar) {
            if (tiket.getKodeTiket().equalsIgnoreCase(kataKunci) || 
                tiket.getNamaKonser().toLowerCase().contains(kataKunci.toLowerCase())) {
                tiket.tampilkanInfo();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new TiketTidakDitemukanException("Gagal: Tiket dengan kata kunci \"" + kataKunci + "\" tidak ditemukan di sistem!");
        }
    }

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
        
        ArrayList<TiketKonser> daftarTiket = new ArrayList<>();
        HashMap<String, String> dataPelanggan = new HashMap<>();
        
        boolean isRunning = true;

        try {
            daftarTiket.add(new TiketVIP("TKT-IU-VIP", "IU HEREH World Tour", 3800000, "VIP-12", "Soundcheck Pass + Official Photocard"));
            daftarTiket.add(new TiketFestival("TKT-BM-FEST", "Bruno Mars Live in Concert", 1750000, "Festival B (Standing Ground)"));
            daftarTiket.add(new TiketCAT("TKT-CP-CAT3", "Coldplay Music of the Spheres", 1250000, "CAT 3 (Numbered Seating)"));
            daftarTiket.add(new TiketCAT("TKT-SO7-CAT1", "Sheila on 7 Tunggu Aku Di", 450000, "CAT 1 (Tribun Lower Deck)"));

            dataPelanggan.put("007", "M. Emil Ghufron");
            dataPelanggan.put("023", "Pham Hanni");
            dataPelanggan.put("024", "Kim Minji");
        } catch (Exception e) {
            System.out.println("Gagal inisialisasi data awal: " + e.getMessage());
        }

        System.out.println("==================================================");
        System.out.println("         SISTEM MANAJEMEN TIKET KONSER MUSIK      ");
        System.out.println("==================================================");

        while (isRunning) {
            System.out.println("\n--------- MENU UTAMA ---------");
            System.out.println("1. Tambah Transaksi Tiket Baru");
            System.out.println("2. Tampilkan Seluruh Data Tiket Terjual");
            System.out.println("3. Cari Tiket");
            System.out.println("4. Kelola Data Pelanggan");
            System.out.println("5. Simulasi Check-In Gate");
            System.out.println("6. Keluar");
            System.out.print("Pilih Menu (1-6): ");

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

                        switch (kat) {
                            case 1 -> {
                                System.out.print("Masukkan Nomor Kursi   : ");
                                String kursi = scanner.nextLine();
                                System.out.print("Masukkan Bonus Benefit : ");
                                String bonus = scanner.nextLine();
                                daftarTiket.add(new TiketVIP(kode, nama, harga, kursi, bonus));
                            }
                            case 2 -> {
                                System.out.print("Masukkan Zona Berdiri  : ");
                                String zona = scanner.nextLine();
                                daftarTiket.add(new TiketFestival(kode, nama, harga, zona));
                            }
                            case 3 -> {
                                System.out.print("Masukkan Nomor Tribun  : ");
                                String tribun = scanner.nextLine();
                                daftarTiket.add(new TiketCAT(kode, nama, harga, tribun));
                            }
                            default -> System.out.println("Kategori tiket tidak valid!");
                        }
                        System.out.println("[SUKSES] Tiket berhasil ditambahkan! (Total Tiket Terdaftar: " + daftarTiket.size() + ")");
                    }

                    case 2 -> {
                        System.out.println("\n================================== DAFTAR TIKET ==================================");
                        if (daftarTiket.isEmpty()) {
                            System.out.println("Belum ada data tiket yang tersimpan.");
                        } else {
                            for (int i = 0; i < daftarTiket.size(); i++) {
                                System.out.print((i + 1) + ". ");
                                daftarTiket.get(i).tampilkanInfo(); 
                                daftarTiket.get(i).hitungBiayaLayanan();

                                if (daftarTiket.get(i) instanceof DapatDisimpan) {
                                    DapatDisimpan sim = (DapatDisimpan) daftarTiket.get(i);
                                    sim.simpanKeWallet();
                                }
                                System.out.println("-----------------------------------------------------------------------------------");
                            }
                        }
                        System.out.println("Total Tiket Terjual: " + TiketKonser.totalTiketTerjual);
                    }

                    case 3 -> {
                        System.out.println("\n--------- FITUR CARI TIKET ---------");
                        System.out.print("Masukkan Kode / Nama Konser yang dicari: ");
                        String kataKunci = scanner.nextLine();

                        try {
                            cariTiket(kataKunci, daftarTiket);
                        } catch (TiketTidakDitemukanException e) {
                            System.out.println("Peringatan: " + e.getMessage());
                        } finally {
                            System.out.println("-> Sesi pencarian tiket selesai dieksekusi.");
                        }
                    }

                    case 4 -> {
                        System.out.println("\n------------- KELOLA DATA PELANGGAN -------------");
                        System.out.println("1. Tambah Pelanggan Baru");
                        System.out.println("2. Cari Pelanggan via ID");
                        System.out.println("3. Tampilkan Semua Pelanggan");
                        System.out.print("Pilih (1-3): ");
                        int subMenu = scanner.nextInt();
                        scanner.nextLine();

                        if (subMenu == 1) {
                            System.out.print("Masukkan ID / Pelanggan: ");
                            String idKey = scanner.nextLine();
                            System.out.print("Masukkan Nama Lengkap Pelanggan: ");
                            String namaVal = scanner.nextLine();
                            dataPelanggan.put(idKey, namaVal);
                            System.out.println("[SUKSES] Pelanggan berhasil ditambahkan!");
                        } else if (subMenu == 2) {
                            System.out.print("Masukkan ID / NPM Pelanggan yang dicari: ");
                            String searchId = scanner.nextLine();
                            if (dataPelanggan.containsKey(searchId)) {
                                System.out.println("-> DITEMUKAN! Nama Pelanggan: " + dataPelanggan.get(searchId));
                            } else {
                                System.out.println("-> Pelanggan dengan ID tersebut tidak terdaftar.");
                            }
                        } else if (subMenu == 3) {
                            System.out.println("\nTotal Pelanggan Terdaftar: " + dataPelanggan.size());
                            for (String key : dataPelanggan.keySet()) {
                                System.out.println("- ID " + key + " | Nama: " + dataPelanggan.get(key));
                            }
                        } else {
                            System.out.println("Sub-menu tidak valid!");
                        }
                    }

                    case 5 -> {
                        System.out.println("\n--------- SIMULASI CHECK-IN ---------");
                        if (daftarTiket.isEmpty()) {
                            System.out.println("Belum ada tiket untuk di-check-in!");
                        } else {
                            System.out.print("Masukkan Nomor Urut Tiket (1-" + daftarTiket.size() + "): ");
                            int idx = scanner.nextInt() - 1;
                            scanner.nextLine();

                            if (idx >= 0 && idx < daftarTiket.size()) {
                                prosesSimulasiCheckIn(daftarTiket.get(idx), scanner); 
                            } else {
                                System.out.println("Nomor tiket tidak valid!");
                            }
                        }
                    }

                    case 6 -> {
                        System.out.println("\nTerima kasih!");
                        isRunning = false;
                    }

                    default -> System.out.println("\n[ERROR] Pilihan menu tidak valid.");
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