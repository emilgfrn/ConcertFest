package com.mycompany.concertfest;

import com.mycompany.concertfest.controller.DashboardController;
import com.mycompany.concertfest.controller.LoginController;
import com.mycompany.concertfest.model.Pelanggan;
import com.mycompany.concertfest.model.SistemKonser;
import com.mycompany.concertfest.model.TiketCAT;
import com.mycompany.concertfest.model.TiketFestival;
import com.mycompany.concertfest.model.TiketVIP;
import com.mycompany.concertfest.view.DialogHelper;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

public class ConcertFest extends Application {

    private static final String PATH_LOGIN_FXML = "/fxml/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/fxml/DashboardView.fxml";

    private SistemKonser sistemKonser;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.sistemKonser = new SistemKonser("ConcertFest Ticketing System");
        this.sistemKonser.bukaSistem();

        try {
            sistemKonser.muatDataDariFile();
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan Muat Data",
                    "Gagal memuat data awal dari berkas: " + e.getMessage());
        }

        if (sistemKonser.getJumlahTiket() == 0) {
            inisialisasiDataAwal();
        }

        primaryStage.setOnCloseRequest(event -> {
            boolean tutup = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar", "Tutup Aplikasi ConcertFest",
                    "Simpan seluruh perubahan data sebelum menutup aplikasi?");
            if (tutup) {
                try {
                    sistemKonser.simpanDataKeFile();
                } catch (IOException e) {
                    DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                            "Data gagal disimpan saat menutup aplikasi: " + e.getMessage());
                }
            } else {
                event.consume();
            }
        });

        tampilkanLogin();
        primaryStage.show();
    }

    private void inisialisasiDataAwal() {
        try {
            sistemKonser.tambahTiket(new TiketVIP("TKT-IU-VIP", "IU HEREH World Tour", 3800000, "VIP-12", "Soundcheck Pass + Official Photocard"));
            sistemKonser.tambahTiket(new TiketFestival("TKT-BM-FEST", "Bruno Mars Live in Concert", 1750000, "Festival B (Standing Ground)"));
            sistemKonser.tambahTiket(new TiketCAT("TKT-CP-CAT3", "Coldplay Music of the Spheres", 1250000, "CAT 3 (Numbered Seating)"));
            sistemKonser.tambahTiket(new TiketCAT("TKT-SO7-CAT1", "Sheila on 7 Tunggu Aku Di", 450000, "CAT 1 (Tribun Lower Deck)"));

            sistemKonser.tambahPelanggan(new Pelanggan("007", "M. Emil Ghufron"));
            sistemKonser.tambahPelanggan(new Pelanggan("023", "Pham Hanni"));
            sistemKonser.tambahPelanggan(new Pelanggan("024", "Kim Minji"));
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Inisialisasi Data", e.getMessage());
        }
    }

    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_LOGIN_FXML));
            Parent root = loader.load();

            LoginController controller = loader.getController();
            controller.setOnLoginSuccess(this::tampilkanDashboard);

            Scene sceneLogin = new Scene(root, 420, 300);
            sceneLogin.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle("ConcertFest - Login Panitia");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat LoginView.fxml: " + e.getMessage());
        }
    }

    private void tampilkanDashboard(String namaPanitia) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(sistemKonser, namaPanitia, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(root, 980, 680);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData
            );

            primaryStage.setTitle("ConcertFest - Dashboard Utama (MVC)");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(980);
            primaryStage.setMinHeight(680);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat DashboardView.fxml: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}