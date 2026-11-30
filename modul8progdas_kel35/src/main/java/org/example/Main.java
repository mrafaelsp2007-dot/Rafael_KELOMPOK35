// Kelompok 35 - Shift 5 | Tugas Modul 8 GUI Programming (Java - JavaFX)
// Program: Sistem Antrian Klinik
package org.example;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.LinkedList;
import java.util.Optional;
import java.util.Queue;

public class Main extends Application {

    // Class Pasien (OOP): menyimpan data satu pasien
    static class Pasien {
        private final String nomor;
        private final String nama;
        private final String poli;
        private final String jenis;

        Pasien(String nomor, String nama, String poli, String jenis) {
            this.nomor = nomor;
            this.nama = nama;
            this.poli = poli;
            this.jenis = jenis;
        }

        String getNomor() { return nomor; }
        String getNama() { return nama; }
        String getPoli() { return poli; }
        String getJenis() { return jenis; }
    }

    // Struktur data Queue (FIFO) untuk antrian pasien
    private final Queue<Pasien> antrian = new LinkedList<>();
    private final ObservableList<Pasien> dataTabel = FXCollections.observableArrayList();
    private int nomorBerikutnya = 1;

    private final Label labelPanggil = new Label("Sedang dipanggil: -");
    private final Label labelJumlah = new Label("Pasien menunggu: 0");

    @Override
    public void start(Stage stage) {
        Label judul = new Label("SISTEM ANTRIAN KLINIK");
        judul.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        judul.setTextFill(Color.WHITE);

        // Komponen input
        TextField inputNama = new TextField();
        inputNama.setPromptText("Masukkan nama pasien");

        ComboBox<String> comboPoli = new ComboBox<>();
        comboPoli.getItems().addAll("Umum", "Gigi", "Anak", "Mata");
        comboPoli.setPromptText("Pilih poliklinik");
        comboPoli.setMaxWidth(Double.MAX_VALUE);

        ToggleGroup grupJenis = new ToggleGroup();
        RadioButton rbUmum = new RadioButton("Umum");
        RadioButton rbBpjs = new RadioButton("BPJS");
        rbUmum.setToggleGroup(grupJenis);
        rbBpjs.setToggleGroup(grupJenis);
        rbUmum.setSelected(true);
        rbUmum.setTextFill(Color.WHITE);
        rbBpjs.setTextFill(Color.WHITE);
        HBox kotakJenis = new HBox(15, rbUmum, rbBpjs);

        // Tombol
        Button btnDaftar = new Button("Daftar Antrian");
        Button btnPanggil = new Button("Panggil Berikutnya");
        Button btnReset = new Button("Reset Antrian");
        btnDaftar.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white;");
        btnPanggil.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white;");
        btnReset.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white;");
        HBox kotakTombol = new HBox(10, btnDaftar, btnPanggil, btnReset);

        // Event handling
        btnDaftar.setOnAction(event -> {
            String nama = inputNama.getText().trim();
            String poli = comboPoli.getValue();

            if (nama.isEmpty() || poli == null) {
                tampilkanPesan(Alert.AlertType.WARNING, "Data Belum Lengkap",
                        "Nama pasien dan poliklinik wajib diisi!");
                return;
            }

            String jenis = rbUmum.isSelected() ? "Umum" : "BPJS";
            String nomor = String.format("A%03d", nomorBerikutnya++);
            antrian.offer(new Pasien(nomor, nama, poli, jenis));
            perbaruiTampilan();

            tampilkanPesan(Alert.AlertType.INFORMATION, "Pendaftaran Berhasil",
                    "Nomor antrian: " + nomor + "\nNama: " + nama + "\nPoli: " + poli);

            inputNama.clear();
            comboPoli.getSelectionModel().clearSelection();
            rbUmum.setSelected(true);
        });

        btnPanggil.setOnAction(event -> {
            Pasien dipanggil = antrian.poll();
            if (dipanggil == null) {
                tampilkanPesan(Alert.AlertType.INFORMATION, "Antrian Kosong",
                        "Tidak ada pasien yang sedang menunggu.");
                return;
            }
            labelPanggil.setText("Sedang dipanggil: " + dipanggil.getNomor()
                    + " - " + dipanggil.getNama() + " (" + dipanggil.getPoli() + ")");
            perbaruiTampilan();
        });

        btnReset.setOnAction(event -> {
            Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION,
                    "Semua data antrian akan dihapus. Lanjutkan?");
            konfirmasi.setTitle("Konfirmasi Reset");
            konfirmasi.setHeaderText(null);
            Optional<ButtonType> pilihan = konfirmasi.showAndWait();
            if (pilihan.isPresent() && pilihan.get() == ButtonType.OK) {
                antrian.clear();
                nomorBerikutnya = 1;
                labelPanggil.setText("Sedang dipanggil: -");
                perbaruiTampilan();
            }
        });

        // Form input
        VBox formInput = new VBox(8,
                buatLabel("Nama Pasien"), inputNama,
                buatLabel("Poliklinik"), comboPoli,
                buatLabel("Jenis Pasien"), kotakJenis,
                kotakTombol
        );
        formInput.setPadding(new Insets(20));
        formInput.setMaxWidth(440);
        formInput.setStyle("-fx-background-color: rgba(255,255,255,0.15);"
                + "-fx-background-radius: 15;");

        // Tabel antrian
        TableView<Pasien> tabel = new TableView<>(dataTabel);
        tabel.getColumns().add(buatKolom("No. Antrian", 100, Pasien::getNomor));
        tabel.getColumns().add(buatKolom("Nama", 140, Pasien::getNama));
        tabel.getColumns().add(buatKolom("Poli", 80, Pasien::getPoli));
        tabel.getColumns().add(buatKolom("Jenis", 80, Pasien::getJenis));
        tabel.setPrefHeight(190);

        labelPanggil.setTextFill(Color.WHITE);
        labelPanggil.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        labelJumlah.setTextFill(Color.WHITE);

        VBox kotakAntrian = new VBox(8, labelPanggil, labelJumlah, tabel);
        kotakAntrian.setPadding(new Insets(20));
        kotakAntrian.setMaxWidth(440);
        kotakAntrian.setStyle("-fx-background-color: rgba(255,255,255,0.15);"
                + "-fx-background-radius: 15;");

        // Watermark kelompok
        Label watermark = new Label("Kelompok35 Shift5");
        watermark.setTextFill(Color.rgb(255, 255, 255, 0.7));
        watermark.setFont(Font.font("Arial", 12));

        VBox root = new VBox(15, judul, formInput, kotakAntrian, watermark);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: linear-gradient("
                + "to bottom right, #141E30, #243B55);");

        Scene scene = new Scene(root, 520, 720);
        stage.setTitle("Sistem Antrian Klinik - Kelompok 35");
        stage.setScene(scene);
        stage.show();
    }

    private Label buatLabel(String teks) {
        Label label = new Label(teks);
        label.setTextFill(Color.WHITE);
        return label;
    }

    private TableColumn<Pasien, String> buatKolom(String judul, double lebar,
            java.util.function.Function<Pasien, String> pengambil) {
        TableColumn<Pasien, String> kolom = new TableColumn<>(judul);
        kolom.setPrefWidth(lebar);
        kolom.setCellValueFactory(data -> new SimpleStringProperty(pengambil.apply(data.getValue())));
        return kolom;
    }

    private void perbaruiTampilan() {
        dataTabel.setAll(antrian);
        labelJumlah.setText("Pasien menunggu: " + antrian.size());
    }

    private void tampilkanPesan(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe, pesan);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
