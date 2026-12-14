package com.mycompany.concertfest;

import java.util.Scanner;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class ConcertFest extends Application {

    private SistemKonser sistemKonser;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarTiket;
    private TextField tfCari;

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

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        sistemKonser = new SistemKonser("ConcertFest Ticketing System");
        sistemKonser.bukaSistem();
        sistemKonser.muatDataDariFile();

        if (sistemKonser.getJumlahTiket() == 0) {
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
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("ConcertFest - Login Panitia");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            sistemKonser.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("CONCERTFEST TICKETING");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        Label lblSubjudul = new Label("Silakan login menggunakan akun panitia (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 300);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Panitia: " + user);
                perbaruiTampilanTiket();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("ConcertFest - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(880);
                primaryStage.setMinHeight(580);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        });

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("CONCERTFEST - DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Panitia: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar tiket untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Tiket Konser Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridTiket = new GridPane();
        gridTiket.setHgap(10);
        gridTiket.setVgap(8);

        ComboBox<String> cbKategori = new ComboBox<>();
        cbKategori.getItems().addAll("Tiket VIP", "Tiket Festival", "Tiket CAT");
        cbKategori.setValue("Tiket VIP");
        cbKategori.setPrefWidth(250);

        TextField tfKodeTiket = new TextField();
        tfKodeTiket.setPromptText("Contoh: TKT-BM-VIP");
        tfKodeTiket.setPrefWidth(250);

        TextField tfNamaKonser = new TextField();
        tfNamaKonser.setPromptText("Contoh: Bruno Mars Live in Concert");
        tfNamaKonser.setPrefWidth(250);

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 1750000");

        Label lblKhusus1 = new Label("Nomor Kursi:");
        TextField tfKhusus1 = new TextField();
        tfKhusus1.setPromptText("Contoh: VIP-12");

        Label lblKhusus2 = new Label("Bonus Benefit:");
        TextField tfKhusus2 = new TextField();
        tfKhusus2.setPromptText("Contoh: Soundcheck Pass + Photocard");

        Button btnTambah = new Button("Tambah Tiket");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridTiket.add(new Label("Kategori Tiket:"), 0, 0);
        gridTiket.add(cbKategori, 1, 0);
        gridTiket.add(new Label("Kode Tiket:"), 0, 1);
        gridTiket.add(tfKodeTiket, 1, 1);
        gridTiket.add(new Label("Nama Konser:"), 0, 2);
        gridTiket.add(tfNamaKonser, 1, 2);
        gridTiket.add(new Label("Harga Dasar (Rp):"), 0, 3);
        gridTiket.add(tfHarga, 1, 3);
        gridTiket.add(lblKhusus1, 0, 4);
        gridTiket.add(tfKhusus1, 1, 4);
        gridTiket.add(lblKhusus2, 0, 5);
        gridTiket.add(tfKhusus2, 1, 5);
        gridTiket.add(btnTambah, 1, 6);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik kode tiket atau nama konser untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Tiket:"), tfCari);

        taDaftarTiket = new TextArea();
        taDaftarTiket.setEditable(false);
        taDaftarTiket.setPrefRowCount(8);
        taDaftarTiket.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarTiket, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridTiket, barCari, taDaftarTiket);
        rootDashboard.setCenter(kontenUtama);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        cbKategori.setOnAction(event -> {
            String kategori = cbKategori.getValue();
            if ("Tiket VIP".equals(kategori)) {
                lblKhusus1.setText("Nomor Kursi:");
                tfKhusus1.setPromptText("Contoh: VIP-12");
                lblKhusus2.setVisible(true);
                lblKhusus2.setManaged(true);
                tfKhusus2.setVisible(true);
                tfKhusus2.setManaged(true);
            } else if ("Tiket Festival".equals(kategori)) {
                lblKhusus1.setText("Zona Berdiri:");
                tfKhusus1.setPromptText("Contoh: Festival B (Standing Ground)");
                lblKhusus2.setVisible(false);
                lblKhusus2.setManaged(false);
                tfKhusus2.setVisible(false);
                tfKhusus2.setManaged(false);
            } else {
                lblKhusus1.setText("Nomor Tribun:");
                tfKhusus1.setPromptText("Contoh: CAT 1 (Tribun Lower Deck)");
                lblKhusus2.setVisible(false);
                lblKhusus2.setManaged(false);
                tfKhusus2.setVisible(false);
                tfKhusus2.setManaged(false);
            }
        });

        btnTambah.setOnAction(event -> {
            try {
                String kategori = cbKategori.getValue();
                String kode = tfKodeTiket.getText().trim();
                String namaKonser = tfNamaKonser.getText().trim();
                double harga = Double.parseDouble(tfHarga.getText().trim());
                String khusus1 = tfKhusus1.getText().trim();

                if (kode.isEmpty() || namaKonser.isEmpty() || khusus1.isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                if ("Tiket VIP".equals(kategori)) {
                    String bonus = tfKhusus2.getText().trim();
                    if (bonus.isEmpty()) {
                        lblStatusBar.setText("Gagal: Bonus benefit VIP wajib diisi!");
                        return;
                    }
                    sistemKonser.tambahTiket(new TiketVIP(kode, namaKonser, harga, khusus1, bonus));
                } else if ("Tiket Festival".equals(kategori)) {
                    sistemKonser.tambahTiket(new TiketFestival(kode, namaKonser, harga, khusus1));
                } else {
                    sistemKonser.tambahTiket(new TiketCAT(kode, namaKonser, harga, khusus1));
                }

                tfKodeTiket.clear();
                tfNamaKonser.clear();
                tfHarga.clear();
                tfKhusus1.clear();
                tfKhusus2.clear();
                perbaruiTampilanTiket();
                lblStatusBar.setText("Sukses: Tiket \"" + namaKonser + "\" (" + kode + ") berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Harga tiket harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnSimpanFile.setOnAction(event -> {
            sistemKonser.simpanDataKeFile();
            lblStatusBar.setText("Data tiket & pelanggan berhasil disimpan ke data_konser.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanTiket();
            lblStatusBar.setText("Daftar tiket berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            sistemKonser.simpanDataKeFile();
            primaryStage.setTitle("ConcertFest - Login Panitia");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarTiket.setText(sistemKonser.cariTiketLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan tiket baru ke katalog konser.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarTiket.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanTiket();
                lblStatusBar.setText("Double-click terdeteksi: Daftar tiket disegarkan.");
            }
        });

        return new Scene(rootDashboard, 920, 620);
    }

    private void perbaruiTampilanTiket() {
        taDaftarTiket.setText(sistemKonser.getSemuaTiketTeks());
        lblStatistik.setText(
                "Sistem: " + sistemKonser.getNamaSistem() + "\n"
              + "Total Tiket     : " + sistemKonser.getJumlahTiket() + "\n"
              + "Total Pelanggan : " + sistemKonser.getJumlahPelanggan()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}