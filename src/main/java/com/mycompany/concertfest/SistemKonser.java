package com.mycompany.concertfest;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class SistemKonser {
    private String namaSistem;
    private GateKonser gateUtama;
    private ArrayList<TiketKonser> daftarTiket;
    private HashMap<String, Pelanggan> dataPelanggan;

    public SistemKonser(String namaSistem) {
        this.namaSistem = namaSistem;
        this.gateUtama = new GateKonser("Gate Utama & Fast Track VIP", 100);
        this.daftarTiket = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    public void bukaSistem() {
        System.out.println("\n*** Menginisialisasi sistem " + this.namaSistem + " ***");
        gateUtama.bukaGate();
    }

    public void tambahTiket(TiketKonser t) {
        daftarTiket.add(t);
        System.out.println("Sukses! Tiket berhasil ditambahkan ke katalog. (Total Tiket: " + daftarTiket.size() + ")");
    }

    public void tambahPelanggan(Pelanggan p) {
        dataPelanggan.put(p.getIdPelanggan(), p);
        System.out.println("Berhasil menambahkan data pelanggan!");
    }

    public void lihatSemuaTiket() {
        if (daftarTiket.isEmpty()) {
            System.out.println("Belum ada tiket yang tersimpan di sistem.");
            return;
        }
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

    public void cariTiket(String kataKunci) throws TiketTidakDitemukanException {
        System.out.println("\nMencari Tiket dengan Kata Kunci: " + kataKunci);
        boolean ditemukan = false;
        for (TiketKonser t : daftarTiket) {
            if (t.getKodeTiket().equalsIgnoreCase(kataKunci) || 
                t.getNamaKonser().toLowerCase().contains(kataKunci.toLowerCase())) {
                t.tampilkanInfo();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new TiketTidakDitemukanException("Gagal: Tiket dengan kata kunci \"" + kataKunci + "\" tidak terdaftar.");
        }
    }

    public void cariPelanggan(String idPelanggan) {
        if (dataPelanggan.containsKey(idPelanggan)) {
            System.out.println("Ditemukan! Nama Pelanggan: " + dataPelanggan.get(idPelanggan).getNama());
        } else {
            System.out.println("Pelanggan dengan ID tersebut tidak terdaftar.");
        }
    }

    public void lihatSemuaPelanggan() {
        System.out.println("Total Pelanggan Terdaftar: " + dataPelanggan.size());
        for (Pelanggan p : dataPelanggan.values()) {
            System.out.println("- ID: " + p.getIdPelanggan() + " | Nama: " + p.getNama());
        }
    }

    public Pelanggan getPelanggan(String idPelanggan) {
        return dataPelanggan.get(idPelanggan);
    }

    public TiketKonser getTiketInt(int index) {
        return daftarTiket.get(index);
    }

    public int getJumlahTiket() {
        return daftarTiket.size();
    }

    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_konser.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(this.daftarTiket);
            mesinPembeku.writeObject(this.dataPelanggan);

            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data berhasil disimpan ke dalam file 'data_konser.dat'.");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        try {
            File cekFile = new File("data_konser.dat");
            if (!cekFile.exists()) return;

            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            this.daftarTiket = (ArrayList<TiketKonser>) mesinPembangkit.readObject();
            this.dataPelanggan = (HashMap<String, Pelanggan>) mesinPembangkit.readObject();

            TiketKonser.totalTiketTerjual = this.daftarTiket.size();

            mesinPembangkit.close();
            System.out.println("-> [SYSTEM LOG] Data sistem berhasil dimuat ulang dari file 'data_konser.dat'.");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
        }
    }

    public void bacaLogTransaksi() {
        System.out.println("\n--- Riwayat Log Transaksi ---");
        try {
            File fileLog = new File("log_transaksi.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada log transaksi yang tercatat.");
                return;
            }

            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log transaksi.");
        }
    }
    
    public String getNamaSistem() {
    return this.namaSistem;
}

public int getJumlahPelanggan() {
    return this.dataPelanggan.size();
}

public String getSemuaTiketTeks() {
    if (daftarTiket.isEmpty()) {
        return "Belum ada tiket yang tersimpan di sistem.";
    }
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < daftarTiket.size(); i++) {
        sb.append(i + 1).append(". ")
          .append(daftarTiket.get(i).getInfoTeks())
          .append("\n");
    }
    return sb.toString();
}

public String cariTiketLiveTeks(String kataKunci) {
    if (kataKunci == null || kataKunci.trim().isEmpty()) {
        return getSemuaTiketTeks();
    }
    StringBuilder sb = new StringBuilder();
    int nomor = 1;
    for (TiketKonser t : daftarTiket) {
        if (t.getKodeTiket().toLowerCase().contains(kataKunci.trim().toLowerCase()) ||
            t.getNamaKonser().toLowerCase().contains(kataKunci.trim().toLowerCase())) {
            sb.append(nomor++).append(". ")
              .append(t.getInfoTeks())
              .append("\n");
        }
    }
    if (sb.length() == 0) {
        return "Tidak ada tiket yang cocok dengan kata kunci: \"" + kataKunci + "\"";
    }
    return sb.toString();
}

public void setNamaSistem(String namaSistem) {
        this.namaSistem = namaSistem;
    }

    public boolean isIdPelangganTerdaftar(String idPelanggan) {
        return dataPelanggan.containsKey(idPelanggan);
    }

    public boolean isKodeTiketTerdaftar(String kodeTiket) {
        for (TiketKonser t : daftarTiket) {
            if (t.getKodeTiket().equalsIgnoreCase(kodeTiket.trim())) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<TiketKonser> getDaftarTiket() {
        return this.daftarTiket;
    }

    public ArrayList<Pelanggan> getDaftarPelanggan() {
        return new ArrayList<>(this.dataPelanggan.values());
    }

    public void hapusTiket(int index) {
        if (index < 0 || index >= daftarTiket.size()) {
            throw new IndexOutOfBoundsException("Indeks tiket tidak valid.");
        }
        daftarTiket.remove(index);
        TiketKonser.totalTiketTerjual = daftarTiket.size();
    }

    public TiketKonser cariTiketObjek(String kataKunci) throws TiketTidakDitemukanException {
        for (TiketKonser t : daftarTiket) {
            if (t.getKodeTiket().equalsIgnoreCase(kataKunci.trim()) ||
                t.getNamaKonser().equalsIgnoreCase(kataKunci.trim())) {
                return t;
            }
        }
        throw new TiketTidakDitemukanException(
                "Tiket dengan kode/nama '" + kataKunci + "' tidak terdaftar di sistem.");
    }

    public String bacaLogTransaksiTeks() {
        File fileLog = new File("log_transaksi.txt");
        if (!fileLog.exists()) {
            return "Belum ada catatan transaksi pada log_transaksi.txt.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}