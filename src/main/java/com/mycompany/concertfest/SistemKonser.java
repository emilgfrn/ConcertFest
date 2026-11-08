import java.util.ArrayList;
import java.util.HashMap;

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
}