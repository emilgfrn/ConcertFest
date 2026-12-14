package com.mycompany.concertfest;

import java.io.IOException;
import java.util.Scanner;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ConcertFest extends Application {

    private SistemKonser sistemKonser;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private DashboardController dashboardController;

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
        muatSceneDashboardFXML();

        primaryStage.setTitle("ConcertFest - Login Panitia");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            boolean tutup = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar", "Tutup Aplikasi ConcertFest",
                    "Simpan seluruh perubahan data sebelum menutup aplikasi?");
            if (tutup) {
                sistemKonser.simpanDataKeFile();
                System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
            } else {
                event.consume();
            }
        });

        primaryStage.show();
    }

    private void muatSceneDashboardFXML() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/concertfest/DashboardView.fxml"));
            Parent rootDashboard = loader.load();
            dashboardController = loader.getController();
            sceneDashboard = new Scene(rootDashboard, 980, 680);

            sceneDashboard.setOnKeyPressed(event -> {
                if (event.isControlDown() && event.getCode() == KeyCode.S && dashboardController != null) {
                    dashboardController.handleSimpanData();
                }
            });
        } catch (IOException | NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memuat FXML",
                    "File DashboardView.fxml tidak ditemukan atau rusak",
                    "Pastikan DashboardView.fxml berada di src/main/resources/com/mycompany/concertfest/.\nDetail: " + e.getMessage());
            e.printStackTrace();
        }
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

            if (user.isEmpty() || pass.isEmpty()) {
                lblInfoLogin.setText("Username dan password wajib diisi!");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Login", "Kolom username dan password tidak boleh kosong.");
                return;
            }

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                if (sceneDashboard == null || dashboardController == null) {
                    muatSceneDashboardFXML();
                    if (sceneDashboard == null) {
                        return;
                    }
                }

                dashboardController.initData(sistemKonser, user, () -> {
                    primaryStage.setTitle("ConcertFest - Login Panitia");
                    primaryStage.setScene(sceneLogin);
                    primaryStage.setResizable(false);
                    primaryStage.setMinWidth(420);
                    primaryStage.setMinHeight(320);
                    primaryStage.setWidth(420);
                    primaryStage.setHeight(330);
                    primaryStage.centerOnScreen();
                });

                primaryStage.setTitle("ConcertFest - Dashboard Utama (FXML)");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(980);
                primaryStage.setMinHeight(680);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Login Gagal", "Username atau password panitia tidak sesuai!");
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

    public static void main(String[] args) {
        launch(args);
    }
}