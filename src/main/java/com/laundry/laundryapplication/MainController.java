package com.laundry.laundryapplication;

import com.laundry.laundryapplication.model.Transaksi;
import com.laundry.laundryapplication.utils.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import javafx.scene.control.TableCell;

import java.io.File;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {
    @FXML
    private ComboBox<String> comboFilterStatus;
    @FXML
    private TableView<Transaksi> tabelOrder;
    @FXML
    private TableColumn<Transaksi, String> colStatus;
    @FXML
    private TableColumn<Transaksi, String> colNomorNota;
    @FXML
    private TableColumn<Transaksi, String> colPelanggan;
    @FXML
    private TableColumn<Transaksi, String> colEstimasi;
    @FXML
    private TableColumn<Transaksi, Double> colTotal;
    @FXML
    private TableColumn<Transaksi, String> colTglMasuk;
    @FXML
    private Label labelInstruksi;
    @FXML
    private VBox detailKonten;
    @FXML
    private Label detailNomorNota;
    @FXML
    private Label detailPelanggan;
    @FXML
    private Label detailStatus;
    @FXML
    private Button btnAksiProses;
    @FXML
    private Button btnAksiSiap;
    @FXML
    private Button btnAksiSelesai;
    @FXML
    private Button btnHapus;
    @FXML
    private MenuItem menuLaporan;
    @FXML
    private MenuItem menuPelanggan;
    @FXML
    private MenuItem menuLayanan;

    private final ObservableList<Transaksi> daftarTransaksi = FXCollections.observableArrayList();
    private Transaksi transaksiTerpilih;

    @FXML
    public void initialize() {
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.equalsIgnoreCase("Diterima")) {
                        setStyle("-fx-text-fill: #0984e3; -fx-font-weight: bold; -fx-background-color: #e1f0fa; -fx-alignment: CENTER; -fx-background-radius: 12;");
                    } else if (item.equalsIgnoreCase("Sedang Diproses")) {
                        setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold; -fx-background-color: #fdf0e0; -fx-alignment: CENTER; -fx-background-radius: 12;");
                    } else if (item.equalsIgnoreCase("Siap Diambil")) {
                        setStyle("-fx-text-fill: #6c5ce7; -fx-font-weight: bold; -fx-background-color: #edeafc; -fx-alignment: CENTER; -fx-background-radius: 12;");
                    } else if (item.equalsIgnoreCase("Selesai")) {
                        setStyle("-fx-text-fill: #00b894; -fx-font-weight: bold; -fx-background-color: #def7f0; -fx-alignment: CENTER; -fx-background-radius: 12;");
                    } else if (item.equalsIgnoreCase("Dibatalkan")) {
                        setStyle("-fx-text-fill: #d63031; -fx-background-color: #fadbd8; -fx-alignment: CENTER; -fx-background-radius: 12;");
                    } else {
                        setStyle("-fx-text-fill: #636e72; -fx-alignment: CENTER;");
                    }
                }
            }
        });
        colNomorNota.setCellValueFactory(new PropertyValueFactory<>("nomorNota"));
        colPelanggan.setCellValueFactory(new PropertyValueFactory<>("namaPelanggan"));
        colEstimasi.setCellValueFactory(new PropertyValueFactory<>("estimasiSelesai"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalHarga"));
        colTotal.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
                    currencyFormat.setMaximumFractionDigits(0);
                    setText(currencyFormat.format(item));
                    setStyle("-fx-alignment: CENTER-RIGHT; -fx-font-weight: bold; -fx-text-fill: #2d3436;");
                }
            }
        });
        colTglMasuk.setCellValueFactory(new PropertyValueFactory<>("tanggalMasuk"));
        comboFilterStatus.setItems(FXCollections.observableArrayList(
                "Tampilkan Semua Aktif", "Diterima", "Sedang Diproses", "Siap Diambil", "Selesai"
        ));
        comboFilterStatus.setValue("Tampilkan Semua Aktif");
        comboFilterStatus.setOnAction(_ -> handleRefreshTabel());

        tabelOrder.getSelectionModel().selectedItemProperty().addListener(
                (_, _, newValue) -> tampilkanDetail(newValue)
        );

        if (menuLaporan != null) {
            menuLaporan.setOnAction(_ -> handleMenuLaporan());
        }
        if (menuPelanggan != null) {
            menuPelanggan.setOnAction(_ -> handleMenuPelanggan());
        }
        if (menuLayanan != null) {
            menuLayanan.setOnAction(_ -> handleMenuLayanan());
        }
        resetDetailPanel();
        handleRefreshTabel();
    }

    @FXML
    void handleRefreshTabel() {
        daftarTransaksi.clear();
        String filter = comboFilterStatus.getValue();
        String sql = getString(filter);
        try (Connection conn = DatabaseConnection.getConnection()) {
            assert conn != null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                if (!"Tampilkan Semua Aktif".equals(filter) && filter != null && !filter.isEmpty()) {
                    ps.setString(1, filter);
                }
                ResultSet rs = ps.executeQuery();

                java.text.SimpleDateFormat fmtTgl = new java.text.SimpleDateFormat("dd MMMM yyyy", java.util.Locale.of("id", "ID"));
                java.text.SimpleDateFormat fmtWaktu = new java.text.SimpleDateFormat("dd MMMM yyyy HH:mm", java.util.Locale.of("id", "ID"));
                while (rs.next()) {
                    java.sql.Date tglEstimasi = rs.getDate("estimasi_selesai");
                    java.sql.Timestamp tglMasuk = rs.getTimestamp("tanggal_masuk");
                    String strEstimasi = (tglEstimasi != null) ? fmtTgl.format(tglEstimasi) : "-";
                    String strMasuk = (tglMasuk != null) ? fmtWaktu.format(tglMasuk) : "-";

                    daftarTransaksi.add(new Transaksi(
                            rs.getInt("id_transaksi"),
                            rs.getString("nomor_nota"),
                            rs.getString("nama_pelanggan"),
                            rs.getString("status"),
                            strEstimasi,
                            strMasuk,
                            rs.getDouble("total_harga")
                    ));
                }
                tabelOrder.setItems(daftarTransaksi);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Database Error", "Gagal memuat data transaksi: " + e.getMessage());
        }
    }

    private static String getString(String filter) {
        String sql = "SELECT t.id_transaksi, t.nomor_nota, p.nama_pelanggan, t.status, " +
                "t.estimasi_selesai, " +
                "t.tanggal_masuk, " +
                "t.total_harga " +
                "FROM transaksi t " +
                "JOIN pelanggan p ON t.id_pelanggan = p.id_pelanggan ";
        if ("Tampilkan Semua Aktif".equals(filter)) {
            sql += "WHERE t.status != 'Selesai' ORDER BY t.tanggal_masuk DESC";
        } else if (filter != null && !filter.isEmpty() && !"Tampilkan Semua".equals(filter)) {
            sql += "WHERE t.status = ? ORDER BY t.tanggal_masuk DESC";
        }
        return sql;
    }

    private void tampilkanDetail(Transaksi transaksi) {
        transaksiTerpilih = transaksi;
        if (transaksi == null) {
            resetDetailPanel();
            return;
        }
        labelInstruksi.setVisible(false);
        detailKonten.setVisible(true);
        if (btnHapus != null) {
            btnHapus.setVisible(true);
        }
        detailNomorNota.setText(transaksi.getNomorNota());
        detailPelanggan.setText(transaksi.getNamaPelanggan());
        detailStatus.setText(transaksi.getStatus());
        updateAksiButtons(transaksi.getStatus());
    }

    private void updateAksiButtons(String status) {
        btnAksiProses.setVisible(false);
        btnAksiSiap.setVisible(false);
        btnAksiSelesai.setVisible(false);
        switch (status) {
            case "Diterima":
                btnAksiProses.setVisible(true);
                break;
            case "Sedang Diproses":
                btnAksiSiap.setVisible(true);
                break;
            case "Siap Diambil":
                btnAksiSelesai.setVisible(true);
                break;
            case "Selesai":
                break;
        }
    }

    private void resetDetailPanel() {
        labelInstruksi.setVisible(true);
        detailKonten.setVisible(false);
        if (btnHapus != null) {
            btnHapus.setVisible(false);
        }
        transaksiTerpilih = null;
        tabelOrder.getSelectionModel().clearSelection();
    }

    @FXML
    void handleUpdateStatus(ActionEvent event) {
        if (transaksiTerpilih == null) return;
        Button clickedButton = (Button) event.getSource();
        String statusBaru = (String) clickedButton.getUserData();
        if ("Selesai".equals(statusBaru)) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Konfirmasi Selesai");
            alert.setHeaderText("Pesanan Selesai");
            alert.setContentText("Apakah Anda yakin pesanan ini sudah selesai diambil? Data akan dipindahkan ke riwayat pendapatan.");
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                pindahkanKePendapatan(transaksiTerpilih.getIdTransaksi(), "Selesai");
                tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Transaksi berhasil diselesaikan dan data tersimpan di riwayat pendapatan.");
                handleRefreshTabel();
                resetDetailPanel();
            }
            return;
        }
        String sql = "UPDATE transaksi SET status = ? WHERE id_transaksi = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            assert conn != null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, statusBaru);
                ps.setInt(2, transaksiTerpilih.getIdTransaksi());
                ps.executeUpdate();
                tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Status order " + transaksiTerpilih.getNomorNota() + " berhasil diupdate ke: " + statusBaru);
                handleRefreshTabel();
                resetDetailPanel();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal update status: " + e.getMessage());
        }
    }

    @FXML
    void handleOrderBaru() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("new-order-view.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Terima Laundry Baru");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            handleRefreshTabel();
        } catch (IOException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal membuka form order baru: " + e.getMessage());
        }
    }

    @FXML
    void handleExportCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Simpan Data Transaksi");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fileChooser.setInitialFileName("Data_Transaksi_Laundry.csv");
        Stage stage = (Stage) tabelOrder.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            saveDataToCSV(file);
        }
    }

    private void saveDataToCSV(File file) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("ID Transaksi,Nomor Nota,Nama Pelanggan,Status,Estimasi Selesai,Tanggal Masuk,Total Harga (Rp)");
            writer.newLine();

            for (Transaksi t : daftarTransaksi) {
                String line = String.format("%d,%s,%s,%s,%s,%s,%.2f",
                        t.getIdTransaksi(),
                        escapeCSV(t.getNomorNota()),
                        escapeCSV(t.getNamaPelanggan()),
                        t.getStatus(),
                        t.getEstimasiSelesai(),
                        t.getTanggalMasuk(),
                        t.getTotalHarga()
                );
                writer.write(line);
                writer.newLine();
            }
            tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Data berhasil diexport ke:\n" + file.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Export Gagal", "Terjadi kesalahan saat menyimpan file: " + e.getMessage());
        }
    }

    private String escapeCSV(String data) {
        if (data == null) return "";
        if (data.contains(",") || data.contains("\"") || data.contains("\n")) {
            data = data.replace("\"", "\"\"");
            return "\"" + data + "\"";
        }
        return data;
    }

    @FXML
    void handleImportPelanggan() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih File Data Pelanggan");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        Stage stage = (Stage) tabelOrder.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            readPelangganFromCSV(file);
        }
    }

    private void readPelangganFromCSV(File file) {
        String sql = "INSERT INTO pelanggan (nama_pelanggan, no_telepon) VALUES (?, ?)";
        int successCount = 0;
        int failCount = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file));
             Connection conn = DatabaseConnection.getConnection()) {
            assert conn != null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] data = line.split(",");
                    if (data.length >= 2) {
                        String nama = data[0].trim();
                        String noTelp = data[1].trim();

                        ps.setString(1, nama);
                        ps.setString(2, noTelp);
                        ps.addBatch();
                        successCount++;
                    } else {
                        failCount++;
                    }
                }
                ps.executeBatch();
                tampilkanAlert(Alert.AlertType.INFORMATION, "Import Selesai",
                        "Berhasil mengimport " + successCount + " pelanggan.\nGagal: " + failCount);

            }
        } catch (IOException | SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal Import", "Error saat membaca file: " + e.getMessage());
        }
    }

    @FXML
    void handleKeluar() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Keluar");
        alert.setHeaderText(null);
        alert.setContentText("Apakah Anda yakin ingin keluar dari aplikasi?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            System.exit(0);
        }
    }

    @FXML
    void handleHapusTransaksi() {
        if (transaksiTerpilih == null) {
            tampilkanAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data yang ingin dihapus terlebih dahulu.");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Hapus");
        alert.setHeaderText("Hapus/Arsipkan Transaksi?");
        alert.setContentText("Data nota " + transaksiTerpilih.getNomorNota() + " akan dipindahkan ke arsip pendapatan (Dibatalkan). Lanjutkan?");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            pindahkanKePendapatan(transaksiTerpilih.getIdTransaksi(), "Dibatalkan");
            tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Data berhasil dipindahkan ke arsip.");
            handleRefreshTabel();
            resetDetailPanel();
        }
    }

    private void tampilkanAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    private void handleMenuLaporan() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("laporan-view.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Cetak Laporan Pendapatan");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal membuka menu laporan: " + e.getMessage());
        }
    }

    private void handleMenuPelanggan() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("pelanggan-view.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Manajemen Data Pelanggan");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            handleRefreshTabel(); // Refresh tabel utama siapa tahu nama pelanggan berubah
        } catch (IOException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal membuka menu pelanggan: " + e.getMessage());
        }
    }

    private void handleMenuLayanan() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("layanan-view.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Manajemen Data Layanan");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            handleRefreshTabel();
        } catch (IOException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal membuka menu layanan: " + e.getMessage());
        }
    }

    private void pindahkanKePendapatan(int idTransaksi, String keterangan) {
        String sqlInsert = "INSERT INTO pendapatan (nomor_nota, nama_pelanggan, nama_layanan, berat_kg, total_harga, tanggal_masuk, tanggal_selesai, keterangan) " +
                "SELECT t.nomor_nota, p.nama_pelanggan, l.nama_layanan, t.berat_kg, t.total_harga, t.tanggal_masuk, NOW(), ? " +
                "FROM transaksi t " +
                "JOIN pelanggan p ON t.id_pelanggan = p.id_pelanggan " +
                "JOIN layanan l ON t.id_layanan = l.id_layanan " +
                "WHERE t.id_transaksi = ?";
        String sqlDelete = "DELETE FROM transaksi WHERE id_transaksi = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            assert conn != null;
            conn.setAutoCommit(false);
            try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert);
                 PreparedStatement psDelete = conn.prepareStatement(sqlDelete)) {
                psInsert.setString(1, keterangan);
                psInsert.setInt(2, idTransaksi);
                psInsert.executeUpdate();
                psDelete.setInt(1, idTransaksi);
                psDelete.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                tampilkanAlert(Alert.AlertType.ERROR, "Gagal Memindahkan Data", "Terjadi kesalahan database: " + e.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}