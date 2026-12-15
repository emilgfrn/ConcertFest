package com.mycompany.concertfest.test;

import com.mycompany.concertfest.model.Pelanggan;
import com.mycompany.concertfest.model.SistemKonser;
import com.mycompany.concertfest.model.TiketCAT;
import com.mycompany.concertfest.model.TiketFestival;
import com.mycompany.concertfest.model.TiketKonser;
import com.mycompany.concertfest.model.TiketVIP;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

public class ModelTest {

    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST CONCERTFEST ===");

        try {
            TiketVIP tiket = new TiketVIP("TKT-IU-VIP", "IU HEREH World Tour", 3800000, "VIP-12", "Soundcheck Pass");
            assert "IU HEREH World Tour".equals(tiket.getNamaKonser()) : "Nama konser tidak sesuai";
            System.out.println("[PASS] TC-01: Pembuatan objek TiketVIP valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        try {
            new TiketFestival("TKT-ERR-01", "Konser Uji Harga", 10000, "Festival A");
            System.out.println("[FAIL] TC-02: Seharusnya melempar IllegalArgumentException.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-02: Validasi rentang harga berhasil menolak input tidak valid.");
        }

        try {
            SistemKonser model = new SistemKonser("Uji Duplikasi", "test_db.dat", "test_log.txt");
            model.tambahTiket(new TiketCAT("TKT-CP-CAT3", "Coldplay", 1250000, "CAT 3"));
            model.tambahTiket(new TiketCAT("TKT-CP-CAT3", "Coldplay Hari 2", 1250000, "CAT 3"));
            System.out.println("[FAIL] TC-03: Seharusnya menolak duplikasi kode tiket.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-03: Duplikasi kode tiket ditolak di Model.");
        }

        try {
            SistemKonser model = new SistemKonser("Uji Enkapsulasi", "test_db.dat", "test_log.txt");
            model.tambahTiket(new TiketFestival("TKT-BM-FEST", "Bruno Mars", 1750000, "Festival B"));
            assert model.getJumlahTiket() == 1 : "Jumlah tiket seharusnya 1";
            List<TiketKonser> readOnly = model.getDaftarTiket();
            readOnly.clear();
            System.out.println("[FAIL] TC-04: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-04: Enkapsulasi unmodifiableList & getJumlahTiket valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-04: " + e.getMessage());
        }

        try {
            SistemKonser model = new SistemKonser("Uji Pelanggan", "test_db.dat", "test_log.txt");
            model.tambahPelanggan(new Pelanggan("007", "M. Emil Ghufron", "emil@unila.ac.id"));
            model.tambahPelanggan(new Pelanggan("007", "Akun Duplikat", "duplikat@unila.ac.id"));
            System.out.println("[FAIL] TC-05: Seharusnya menolak duplikasi ID pelanggan.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-05: Duplikasi ID pelanggan ditolak di Model.");
        }

        String fileDbUji = "test_konser.dat";
        String fileLogUji = "test_log_konser.txt";
        try {
            SistemKonser modelSimpan = new SistemKonser("Uji I/O", fileDbUji, fileLogUji);
            modelSimpan.tambahTiket(new TiketVIP("TKT-UJI-01", "Konser Uji Persistensi", 2500000, "VIP-01", "Merchandise"));
            modelSimpan.tambahPelanggan(new Pelanggan("007", "M. Emil Ghufron", "emil@unila.ac.id"));
            modelSimpan.prosesPembelian("007", 0, LocalDate.now());
            modelSimpan.simpanDataKeFile();

            SistemKonser modelMuat = new SistemKonser("Uji I/O", fileDbUji, fileLogUji);
            modelMuat.muatDataDariFile();

            TiketKonser ditemukan = modelMuat.cariTiketObjek("TKT-UJI-01");
            assert ditemukan != null && modelMuat.getJumlahTiket() == 1 : "Tiket gagal dimuat";
            assert modelMuat.getJumlahPelanggan() == 1 : "Pelanggan gagal dimuat";
            assert modelMuat.bacaLogTransaksiTeks().contains("007") : "Log transaksi tidak tercatat";
            System.out.println("[PASS] TC-06: Integrasi File I/O (.dat & .txt) berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-06: " + e.getMessage());
        } finally {
            new File(fileDbUji).delete();
            new File(fileLogUji).delete();
        }
    }
}