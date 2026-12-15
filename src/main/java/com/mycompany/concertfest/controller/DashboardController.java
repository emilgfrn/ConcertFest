package com.mycompany.concertfest.controller;

import com.mycompany.concertfest.model.Pelanggan;
import com.mycompany.concertfest.model.SistemKonser;
import com.mycompany.concertfest.model.TiketCAT;
import com.mycompany.concertfest.model.TiketFestival;
import com.mycompany.concertfest.model.TiketKonser;
import com.mycompany.concertfest.model.TiketTidakDitemukanException;
import com.mycompany.concertfest.model.TiketVIP;
import com.mycompany.concertfest.view.DialogHelper;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private static final String STYLE_ERROR_BORDER = "-fx-border-color: #dc2626;";
    private static final int PANJANG_MINIMAL_TEKS = 3;
    private static final List<String> DAFTAR_JENIS_EVENT =
            List.of("Konser Musik", "World Tour", "Festival Musik", "Fanmeeting", "Konser Lokal");
    private static final List<String> DAFTAR_ALASAN_REFUND =
            List.of("Jadwal Bentrok", "Kondisi Kesehatan", "Perubahan Rencana", "Kendala Transportasi");

    private SistemKonser sistemKonser;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulSistem;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    @FXML private ToggleGroup tgKategoriTiket;
    @FXML private RadioButton rbVIP;
    @FXML private RadioButton rbFestival;
    @FXML private RadioButton rbCAT;

    @FXML private TextField tfKodeTiket;
    @FXML private Label lblErrorKode;
    @FXML private TextField tfNamaKonser;
    @FXML private Label lblErrorNamaKonser;
    @FXML private ComboBox<String> cbJenisEvent;
    @FXML private Label lblErrorJenisEvent;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrorHarga;
    @FXML private DatePicker dpTanggalKonser;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus1;
    @FXML private TextField tfKhusus1;
    @FXML private Label lblErrorKhusus1;
    @FXML private Label lblKhusus2;
    @FXML private TextField tfKhusus2;
    @FXML private Label lblErrorKhusus2;
    @FXML private TextArea taDeskripsi;
    @FXML private CheckBox chkTersedia;

    @FXML private TextField tfCariTiket;
    @FXML private ListView<String> lvTiket;

    @FXML private TextField tfIdPelanggan;
    @FXML private Label lblErrorIdPelanggan;
    @FXML private TextField tfNamaPelanggan;
    @FXML private Label lblErrorNamaPelanggan;
    @FXML private TextField tfEmail;
    @FXML private Label lblErrorEmail;
    @FXML private CheckBox chkSetujuAturan;
    @FXML private Label lblErrorSetuju;
    @FXML private ListView<String> lvPelanggan;

    @FXML private TextField tfIdPelangganBeli;
    @FXML private ComboBox<String> cbPilihTiket;
    @FXML private DatePicker dpTanggalBeli;
    @FXML private TextArea taLogTransaksi;

    @FXML
    public void initialize() {
        cbJenisEvent.getItems().addAll(DAFTAR_JENIS_EVENT);
        dpTanggalKonser.setValue(LocalDate.now());
        dpTanggalBeli.setValue(LocalDate.now());
    }

    public void initData(SistemKonser sistem, String namaPanitia, Runnable onLogout) {
        this.sistemKonser = sistem;
        this.onLogoutCallback = onLogout;

        lblJudulSistem.setText(sistemKonser.getNamaSistem().toUpperCase());
        lblPetugasAktif.setText("Panitia: " + namaPanitia);
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihKategori(ActionEvent event) {
        if (rbVIP.isSelected()) {
            lblKhusus1.setText("Nomor Kursi:");
            tfKhusus1.setPromptText("Contoh: VIP-12");
            setVisibleKhusus2(true);
        } else if (rbFestival.isSelected()) {
            lblKhusus1.setText("Zona Berdiri:");
            tfKhusus1.setPromptText("Contoh: Festival B (Standing Ground)");
            setVisibleKhusus2(false);
        } else {
            lblKhusus1.setText("Nomor Tribun:");
            tfKhusus1.setPromptText("Contoh: CAT 1 (Tribun Lower Deck)");
            setVisibleKhusus2(false);
        }
        lblErrorKhusus1.setText("");
        tfKhusus1.setStyle("");
        lblErrorKhusus2.setText("");
        tfKhusus2.setStyle("");
    }

    private void setVisibleKhusus2(boolean tampil) {
        lblKhusus2.setVisible(tampil);
        lblKhusus2.setManaged(tampil);
        tfKhusus2.setVisible(tampil);
        tfKhusus2.setManaged(tampil);
        lblErrorKhusus2.setVisible(tampil);
        lblErrorKhusus2.setManaged(tampil);
    }

    @FXML
    private void handleAksiTiket(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahTiket".equals(sumber.getId())) {
            prosesTambahTiket();
        } else if ("btnResetTiket".equals(sumber.getId())) {
            resetFormTiket();
            lblStatusBar.setText("Form tiket dibersihkan.");
        }
    }

    @FXML
    private void handleKeyFormTiket(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahTiket();
        }
    }

    private void prosesTambahTiket() {
        if (!validasiInputTiket()) {
            return;
        }
        try {
            TiketKonser tiketBaru = buatTiketDariForm();
            String kodeTersimpan = tiketBaru.getKodeTiket();
            String namaTersimpan = tiketBaru.getNamaKonser();

            sistemKonser.tambahTiket(tiketBaru);
            resetFormTiket();
            refreshSemuaTampilan();

            lblStatusBar.setText("Tiket \"" + namaTersimpan + "\" (" + kodeTersimpan + ") berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Tiket konser berhasil ditambahkan ke " + sistemKonser.getNamaSistem() + ".");
        } catch (NumberFormatException e) {
            setErrorField(tfHarga, lblErrorHarga, "Pastikan harga tiket berupa angka.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom Harga Dasar hanya boleh diisi angka.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfKodeTiket, lblErrorKode, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar",
                    "Data Tidak Memenuhi Ketentuan", e.getMessage());
        }
    }

    private boolean validasiInputTiket() {
        bersihkanErrorTiket();
        boolean isValid = true;

        String kode = tfKodeTiket.getText().trim();
        if (kode.isEmpty()) {
            setErrorField(tfKodeTiket, lblErrorKode, "Kode tiket wajib diisi.");
            isValid = false;
        } else if (!kode.matches(TiketKonser.POLA_KODE_TIKET)) {
            setErrorField(tfKodeTiket, lblErrorKode, "Kode tiket 4-20 karakter (huruf, angka, atau '-').");
            isValid = false;
        }

        String namaKonser = tfNamaKonser.getText().trim();
        if (namaKonser.isEmpty()) {
            setErrorField(tfNamaKonser, lblErrorNamaKonser, "Nama konser wajib diisi.");
            isValid = false;
        } else if (namaKonser.length() < PANJANG_MINIMAL_TEKS) {
            setErrorField(tfNamaKonser, lblErrorNamaKonser,
                    "Nama konser minimal terdiri dari " + PANJANG_MINIMAL_TEKS + " karakter.");
            isValid = false;
        }

        if (cbJenisEvent.getValue() == null) {
            cbJenisEvent.setStyle(STYLE_ERROR_BORDER);
            lblErrorJenisEvent.setText("Silakan pilih salah satu jenis event.");
            isValid = false;
        }

        if (tfHarga.getText().trim().isEmpty()) {
            setErrorField(tfHarga, lblErrorHarga, "Harga dasar tiket wajib diisi.");
            isValid = false;
        }

        if (dpTanggalKonser.getValue() == null) {
            dpTanggalKonser.setStyle(STYLE_ERROR_BORDER);
            lblErrorTanggal.setText("Tanggal konser wajib dipilih.");
            isValid = false;
        }

        if (tfKhusus1.getText().trim().isEmpty()) {
            setErrorField(tfKhusus1, lblErrorKhusus1, "Kolom ini wajib diisi.");
            isValid = false;
        }

        if (rbVIP.isSelected() && tfKhusus2.getText().trim().isEmpty()) {
            setErrorField(tfKhusus2, lblErrorKhusus2, "Bonus benefit VIP wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Tiket Belum Lengkap",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan.");
        }
        return isValid;
    }

    private TiketKonser buatTiketDariForm() {
        String kode = tfKodeTiket.getText().trim();
        String namaKonser = tfNamaKonser.getText().trim();
        double harga = Double.parseDouble(tfHarga.getText().trim());
        String khusus1 = tfKhusus1.getText().trim();
        String khusus2 = tfKhusus2.getText().trim();

        TiketKonser tiketBaru;
        if (rbVIP.isSelected()) {
            tiketBaru = new TiketVIP(kode, namaKonser, harga, khusus1, khusus2);
        } else if (rbFestival.isSelected()) {
            tiketBaru = new TiketFestival(kode, namaKonser, harga, khusus1);
        } else {
            tiketBaru = new TiketCAT(kode, namaKonser, harga, khusus1);
        }

        tiketBaru.setJenisEvent(cbJenisEvent.getValue());
        tiketBaru.setTanggalKonser(dpTanggalKonser.getValue());
        tiketBaru.setDeskripsi(taDeskripsi.getText().trim());
        tiketBaru.setTersedia(chkTersedia.isSelected());
        return tiketBaru;
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListTiket(tfCariTiket.getText());
        lblStatusBar.setText("Filter aktif: \"" + tfCariTiket.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarTiket(MouseEvent event) {
        int idxList = lvTiket.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            return;
        }

        TiketKonser terpilih = sistemKonser.getTiketInt(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Tiket Konser",
                    terpilih.getNamaKonser(), terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f) — Gunakan tombol di bawah untuk Refund/Hapus.",
                    terpilih.getNamaKonser(), event.getX(), event.getY()));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Tiket (Exact)", "Pencarian Kode atau Nama Konser",
                "Masukkan kode tiket (misal: TKT-BM-FEST) atau nama lengkap konser:", "");

        hasil.ifPresent(kataCari -> {
            if (kataCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "Kata kunci pencarian tidak boleh kosong.");
                return;
            }
            try {
                TiketKonser ditemukan = sistemKonser.cariTiketObjek(kataCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Tiket Ditemukan",
                        ditemukan.getNamaKonser(), ditemukan.getDetailLengkap());
            } catch (TiketTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        });
    }

    @FXML
    private void handleAjukanRefund(ActionEvent event) {
        int idxList = lvTiket.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan",
                    "Pilih terlebih dahulu satu tiket pada daftar sebelum mengajukan refund.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        TiketKonser terpilih = sistemKonser.getTiketInt(idxAsli);

        if (!sistemKonser.apakahDapatDirefund(idxAsli)) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung",
                    "Tiket \"" + terpilih.getNamaKonser()
                            + "\" tidak menerapkan kontrak DapatDirefund (tidak dapat direfund).");
            return;
        }

        Optional<String> hasilAlasan = DialogHelper.tampilkanPilihan(
                "Ajukan Refund Tiket", "Pengajuan Refund untuk: " + terpilih.getNamaKonser(),
                "Pilih alasan pengajuan refund:", DAFTAR_ALASAN_REFUND.get(0), DAFTAR_ALASAN_REFUND);

        hasilAlasan.ifPresent(alasan -> {
            try {
                sistemKonser.ajukanRefundTiket(idxAsli, alasan);
                lblStatusBar.setText("Refund diajukan untuk \"" + terpilih.getNamaKonser() + "\" dengan alasan: " + alasan + ".");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Refund Diproses",
                        "Pengajuan refund untuk tiket \"" + terpilih.getNamaKonser()
                                + "\" (" + terpilih.getKodeTiket() + ") berhasil diproses.\nAlasan: " + alasan);
            } catch (IllegalArgumentException | IllegalStateException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Mengajukan Refund", e.getMessage());
            }
        });
    }

    @FXML
    private void handleHapusTiket(ActionEvent event) {
        int idxList = lvTiket.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih tiket yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        TiketKonser target = sistemKonser.getTiketInt(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Tiket: " + target.getNamaKonser() + " (" + target.getKodeTiket() + ")",
                "Apakah Anda yakin ingin menghapus tiket ini secara permanen?");

        if (setuju) {
            sistemKonser.hapusTiket(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Tiket \"" + target.getNamaKonser() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data tiket berhasil dihapus.");
        }
    }

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPelanggan".equals(sumber.getId())) {
            resetFormPelanggan();
            return;
        }
        prosesDaftarPelanggan();
    }

    private void prosesDaftarPelanggan() {
        if (!validasiFormPelanggan()) {
            return;
        }

        String id = tfIdPelanggan.getText().trim();
        String nama = tfNamaPelanggan.getText().trim();
        String email = tfEmail.getText().trim();

        try {
            sistemKonser.tambahPelanggan(new Pelanggan(id, nama, email));
            resetFormPelanggan();
            refreshSemuaTampilan();
            lblStatusBar.setText("Pelanggan baru terdaftar: " + nama + " (" + id + ")");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                    "Pelanggan " + nama + " berhasil didaftarkan ke sistem.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pendaftaran Ditolak", e.getMessage());
        }
    }

    private boolean validasiFormPelanggan() {
        bersihkanErrorPelanggan();
        boolean isValid = true;

        String id = tfIdPelanggan.getText().trim();
        String nama = tfNamaPelanggan.getText().trim();
        String email = tfEmail.getText().trim();

        if (id.isEmpty()) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID Pelanggan wajib diisi.");
            isValid = false;
        } else if (!id.matches(Pelanggan.POLA_ID)) {
            setErrorField(tfIdPelanggan, lblErrorIdPelanggan, "ID Pelanggan harus terdiri dari 3-10 digit angka.");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan, "Nama lengkap wajib diisi.");
            isValid = false;
        } else if (nama.length() < PANJANG_MINIMAL_TEKS) {
            setErrorField(tfNamaPelanggan, lblErrorNamaPelanggan,
                    "Nama minimal " + PANJANG_MINIMAL_TEKS + " karakter.");
            isValid = false;
        }

        if (!email.matches(Pelanggan.POLA_EMAIL)) {
            setErrorField(tfEmail, lblErrorEmail, "Format email tidak valid (cth: nama@domain.com).");
            isValid = false;
        }

        if (!chkSetujuAturan.isSelected()) {
            lblErrorSetuju.setText("Wajib menyetujui syarat & ketentuan konser.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pelanggan Gagal",
                    "Periksa kembali kolom ID Pelanggan, Nama, Email, dan persetujuan syarat.");
        }
        return isValid;
    }

    @FXML
    private void handleProsesBeli(ActionEvent event) {
        String id = tfIdPelangganBeli.getText().trim();
        int idxTiket = cbPilihTiket.getSelectionModel().getSelectedIndex();
        LocalDate tglBeli = dpTanggalBeli.getValue();

        if (id.isEmpty() || idxTiket < 0 || tglBeli == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi ID pelanggan pembeli, pilihan tiket konser, dan tanggal pembelian.");
            return;
        }

        try {
            String struk = sistemKonser.prosesPembelian(id, idxTiket, tglBeli);
            taLogTransaksi.setText(sistemKonser.bacaLogTransaksiTeks());
            lblStatusBar.setText("Transaksi pembelian dicatat untuk ID " + id + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Pembelian Tiket",
                    "Transaksi Berhasil", struk);
        } catch (IllegalArgumentException | IllegalStateException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pembelian Ditolak", e.getMessage());
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Mencatat Log",
                    "Gagal menulis log transaksi: " + e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(sistemKonser.bacaLogTransaksiTeks());
        lblStatusBar.setText("File log_transaksi.txt berhasil dimuat ulang.");
    }

    @FXML
    private void handleUbahNamaSistem(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Sistem", "Pembaruan Identitas Sistem Konser",
                "Masukkan nama sistem baru:", sistemKonser.getNamaSistem());

        hasil.ifPresent(namaBaru -> {
            try {
                sistemKonser.setNamaSistem(namaBaru);
                lblJudulSistem.setText(sistemKonser.getNamaSistem().toUpperCase());
                lblStatusBar.setText("Nama sistem diubah menjadi: " + sistemKonser.getNamaSistem());
            } catch (IllegalArgumentException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Tidak Valid", e.getMessage());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        try {
            sistemKonser.simpanDataKeFile();
            lblStatusBar.setText("Data tiket & pelanggan berhasil disimpan ke data_konser.dat.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                    "Seluruh data tiket dan pelanggan telah diserialisasi ke data_konser.dat.");
        } catch (IOException e) {
            lblStatusBar.setText("Gagal menyimpan data: " + e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                    "Terjadi kesalahan saat menulis data_konser.dat: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            try {
                sistemKonser.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Peringatan Simpan Data",
                        "Gagal menyimpan otomatis saat logout: " + e.getMessage());
            }
            onLogoutCallback.run();
        }
    }

    private void refreshSemuaTampilan() {
        muatListTiket(tfCariTiket.getText());

        lvPelanggan.getItems().clear();
        for (Pelanggan p : sistemKonser.getDaftarPelanggan()) {
            lvPelanggan.getItems().add(p.getIdPelanggan() + " — " + p.getNama() + " (" + p.getEmail() + ")");
        }

        cbPilihTiket.getItems().clear();
        for (TiketKonser t : sistemKonser.getDaftarTiket()) {
            cbPilihTiket.getItems().add(t.getKodeTiket() + " - " + t.getNamaKonser() + " (" + t.getJenisEvent() + ")");
        }

        taLogTransaksi.setText(sistemKonser.bacaLogTransaksiTeks());
        lblStatistik.setText("Tiket: " + sistemKonser.getJumlahTiket()
                + " | Pelanggan: " + sistemKonser.getJumlahPelanggan());
    }

    private void muatListTiket(String filter) {
        lvTiket.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        List<TiketKonser> semua = sistemKonser.getDaftarTiket();

        for (int i = 0; i < semua.size(); i++) {
            TiketKonser t = semua.get(i);
            if (kunci.isEmpty()
                    || t.getKodeTiket().toLowerCase().contains(kunci)
                    || t.getNamaKonser().toLowerCase().contains(kunci)) {
                lvTiket.getItems().add((indeksTampil.size() + 1) + ". " + t.getInfoTeks()
                        + " [" + t.getJenisEvent() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle(STYLE_ERROR_BORDER);
        labelError.setText(pesan);
    }

    private void bersihkanErrorTiket() {
        tfKodeTiket.setStyle("");
        lblErrorKode.setText("");
        tfNamaKonser.setStyle("");
        lblErrorNamaKonser.setText("");
        cbJenisEvent.setStyle("");
        lblErrorJenisEvent.setText("");
        tfHarga.setStyle("");
        lblErrorHarga.setText("");
        dpTanggalKonser.setStyle("");
        lblErrorTanggal.setText("");
        tfKhusus1.setStyle("");
        lblErrorKhusus1.setText("");
        tfKhusus2.setStyle("");
        lblErrorKhusus2.setText("");
    }

    private void resetFormTiket() {
        bersihkanErrorTiket();
        rbVIP.setSelected(true);
        handlePilihKategori(null);
        tfKodeTiket.clear();
        tfNamaKonser.clear();
        cbJenisEvent.getSelectionModel().clearSelection();
        tfHarga.clear();
        dpTanggalKonser.setValue(LocalDate.now());
        tfKhusus1.clear();
        tfKhusus2.clear();
        taDeskripsi.clear();
        chkTersedia.setSelected(true);
    }

    private void bersihkanErrorPelanggan() {
        tfIdPelanggan.setStyle("");
        lblErrorIdPelanggan.setText("");
        tfNamaPelanggan.setStyle("");
        lblErrorNamaPelanggan.setText("");
        tfEmail.setStyle("");
        lblErrorEmail.setText("");
        lblErrorSetuju.setText("");
    }

    private void resetFormPelanggan() {
        bersihkanErrorPelanggan();
        tfIdPelanggan.clear();
        tfNamaPelanggan.clear();
        tfEmail.clear();
        chkSetujuAturan.setSelected(false);
    }
}