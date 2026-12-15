package com.mycompany.concertfest.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

public class SistemKonser {

    private static final String DEFAULT_FILE_DATABASE = "data_konser.dat";
    private static final String DEFAULT_FILE_LOG = TransaksiPembelian.DEFAULT_FILE_LOG;
    private static final int PANJANG_MINIMAL_NAMA_SISTEM = 3;

    private String namaSistem;
    private final String fileDatabase;
    private final String fileLog;
    private GateKonser gateUtama;
    private ArrayList<TiketKonser> daftarTiket;
    private HashMap<String, Pelanggan> dataPelanggan;

    public SistemKonser(String namaSistem) {
        this(namaSistem, DEFAULT_FILE_DATABASE, DEFAULT_FILE_LOG);
    }

    public SistemKonser(String namaSistem, String fileDatabase, String fileLog) {
        this.namaSistem = namaSistem;
        this.fileDatabase = fileDatabase;
        this.fileLog = fileLog;
        this.gateUtama = new GateKonser("Gate Utama Stadion", 200);
        this.daftarTiket = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
    }

    public void bukaSistem() {
        gateUtama.bukaGate();
    }

    public String getNamaSistem() {
        return this.namaSistem;
    }

    public void setNamaSistem(String namaSistem) {
        if (namaSistem == null || namaSistem.trim().length() < PANJANG_MINIMAL_NAMA_SISTEM) {
            throw new IllegalArgumentException(
                    "Nama sistem minimal " + PANJANG_MINIMAL_NAMA_SISTEM + " karakter.");
        }
        this.namaSistem = namaSistem.trim();
    }

    public int getJumlahTiket() {
        return this.daftarTiket.size();
    }

    public int getJumlahPelanggan() {
        return this.dataPelanggan.size();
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

    public Pelanggan getPelanggan(String idPelanggan) {
        return dataPelanggan.get(idPelanggan);
    }

    public TiketKonser getTiketInt(int index) {
        if (index < 0 || index >= daftarTiket.size()) {
            throw new IndexOutOfBoundsException("Indeks tiket tidak valid.");
        }
        return daftarTiket.get(index);
    }

    public List<TiketKonser> getDaftarTiket() {
        return Collections.unmodifiableList(this.daftarTiket);
    }

    public List<Pelanggan> getDaftarPelanggan() {
        return Collections.unmodifiableList(new ArrayList<>(this.dataPelanggan.values()));
    }

    public void tambahTiket(TiketKonser tiketBaru) {
        if (tiketBaru == null) {
            throw new IllegalArgumentException("Objek tiket tidak boleh null.");
        }
        if (isKodeTiketTerdaftar(tiketBaru.getKodeTiket())) {
            throw new IllegalArgumentException(
                    "Kode tiket " + tiketBaru.getKodeTiket() + " sudah terdaftar (duplikasi ditolak).");
        }
        daftarTiket.add(tiketBaru);
    }

    public void tambahPelanggan(Pelanggan pelangganBaru) {
        if (pelangganBaru == null) {
            throw new IllegalArgumentException("Objek pelanggan tidak boleh null.");
        }
        if (dataPelanggan.containsKey(pelangganBaru.getIdPelanggan())) {
            throw new IllegalArgumentException(
                    "ID " + pelangganBaru.getIdPelanggan() + " sudah terdaftar (duplikasi ditolak).");
        }
        dataPelanggan.put(pelangganBaru.getIdPelanggan(), pelangganBaru);
    }

    public void hapusTiket(int index) {
        if (index < 0 || index >= daftarTiket.size()) {
            throw new IndexOutOfBoundsException("Indeks tiket tidak valid.");
        }
        daftarTiket.remove(index);
        TiketKonser.totalTiketTerjual = daftarTiket.size();
    }

    public TiketKonser cariTiketObjek(String kataKunci) throws TiketTidakDitemukanException {
        if (kataKunci == null || kataKunci.isBlank()) {
            throw new TiketTidakDitemukanException("Kata kunci pencarian tidak boleh kosong.");
        }
        for (TiketKonser t : daftarTiket) {
            if (t.getKodeTiket().equalsIgnoreCase(kataKunci.trim())
                    || t.getNamaKonser().equalsIgnoreCase(kataKunci.trim())) {
                return t;
            }
        }
        throw new TiketTidakDitemukanException(
                "Tiket dengan kode/nama '" + kataKunci + "' tidak terdaftar di sistem.");
    }

    public boolean apakahDapatDirefund(int index) {
        return getTiketInt(index) instanceof DapatDirefund;
    }

    public void ajukanRefundTiket(int index, String alasan) {
        if (alasan == null || alasan.isBlank()) {
            throw new IllegalArgumentException("Alasan refund tidak boleh kosong.");
        }
        TiketKonser target = getTiketInt(index);
        if (!(target instanceof DapatDirefund)) {
            throw new IllegalStateException(
                    "Tiket \"" + target.getNamaKonser() + "\" tidak menerapkan kontrak DapatDirefund (tidak dapat direfund).");
        }
        ((DapatDirefund) target).ajukanRefund(alasan.trim());
    }

    
    /**
     * Memvalidasi aturan bisnis pembelian tiket dan mencatat log transaksi ke berkas teks.
     *
     * @param idPelanggan ID pelanggan terdaftar
     * @param indexTiket  indeks tiket yang dibeli
     * @param tanggalBeli tanggal transaksi pembelian
     * @return ringkasan struk pembelian untuk ditampilkan pada antarmuka
     * @throws IOException              jika gagal menulis log ke berkas teks
     * @throws IllegalArgumentException jika pelanggan tidak ditemukan atau parameter kosong
     * @throws IllegalStateException    jika tiket berstatus tidak tersedia untuk dijual
     */
    public String prosesPembelian(String idPelanggan, int indexTiket, LocalDate tanggalBeli) throws IOException {
        if (idPelanggan == null || idPelanggan.isBlank() || tanggalBeli == null) {
            throw new IllegalArgumentException("ID pelanggan pembeli dan tanggal pembelian wajib diisi.");
        }
        Pelanggan pembeli = dataPelanggan.get(idPelanggan.trim());
        if (pembeli == null) {
            throw new IllegalArgumentException(
                    "ID \"" + idPelanggan + "\" belum terdaftar. Daftarkan di tab Manajemen Pelanggan terlebih dahulu.");
        }
        TiketKonser item = getTiketInt(indexTiket);
        if (!item.isTersedia()) {
            throw new IllegalStateException(
                    "Tiket \"" + item.getNamaKonser() + "\" berstatus tidak tersedia untuk dijual.");
        }
        return TransaksiPembelian.catatTransaksi(pembeli, item, tanggalBeli, fileLog);
    }

    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            oos.writeObject(this.daftarTiket);
            oos.writeObject(this.dataPelanggan);
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File fileDb = new File(fileDatabase);
        if (!fileDb.exists()) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileDb))) {
            this.daftarTiket = (ArrayList<TiketKonser>) ois.readObject();
            this.dataPelanggan = (HashMap<String, Pelanggan>) ois.readObject();
            TiketKonser.totalTiketTerjual = this.daftarTiket.size();
        }
    }

    public String bacaLogTransaksiTeks() {
        File berkasLog = new File(fileLog);
        if (!berkasLog.exists()) {
            return "Belum ada catatan transaksi pada " + fileLog + ".";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(berkasLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}