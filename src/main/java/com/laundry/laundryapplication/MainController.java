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
import java.io.File;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.Writer;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;
import java.util.StringTokenizer;
import java.util.HashMap;
import java.util.Map;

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
    private Button btnAksiCuci;
    @FXML
    private Button btnAksiKering;
    @FXML
    private Button btnAksiSetrika;
    @FXML
    private Button btnAksiSiap;
    @FXML
    private Button btnAksiSelesai;
    @FXML
    private Button btnOrderBaru;
    @FXML
    private Button btnRefresh;
    @FXML
    private Button btnCetakNota;
    @FXML
    private Button btnHapus;
    @FXML
    private VBox panelDetail;

    @FXML
    private MenuItem menuLaporan;
    @FXML
    private MenuItem menuLayanan;
    @FXML
    private MenuItem menuPelanggan;

    private final ObservableList<Transaksi> daftarTransaksi = FXCollections.observableArrayList();
    private Transaksi transaksiTerpilih;

    @FXML
    public void initialize() {
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colNomorNota.setCellValueFactory(new PropertyValueFactory<>("nomorNota"));
        colPelanggan.setCellValueFactory(new PropertyValueFactory<>("namaPelanggan"));
        colEstimasi.setCellValueFactory(new PropertyValueFactory<>("estimasiSelesai"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalHarga"));
        colTglMasuk.setCellValueFactory(new PropertyValueFactory<>("tanggalMasuk"));

        comboFilterStatus.setItems(FXCollections.observableArrayList(
                "Tampilkan Semua Aktif", "Diterima", "Dicuci", "Dikeringkan", "Disetrika", "Siap Diambil", "Selesai"
        ));
        comboFilterStatus.setValue("Tampilkan Semua Aktif");
        comboFilterStatus.setOnAction(event -> handleRefreshTabel(null));

        tabelOrder.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> tampilkanDetail(newValue)
        );

        if (menuLaporan != null) {
            menuLaporan.setOnAction(event -> handleMenuLaporan());
        }

        resetDetailPanel();
        handleRefreshTabel(null);
    }

    @FXML
    void handleRefreshTabel(ActionEvent event) {
        daftarTransaksi.clear();
        String filter = comboFilterStatus.getValue();
        String sql = "SELECT t.id_transaksi, t.nomor_nota, p.nama_pelanggan, t.status, " +
                "DATE_FORMAT(t.estimasi_selesai, '%d-%m-%Y') as estimasi, " +
                "DATE_FORMAT(t.tanggal_masuk, '%d-%m-%Y %H:%i') as masuk, t.total_harga " +
                "FROM transaksi t " +
                "JOIN pelanggan p ON t.id_pelanggan = p.id_pelanggan ";
        if ("Tampilkan Semua Aktif".equals(filter)) {
            sql += "WHERE t.status != 'Selesai' ORDER BY t.tanggal_masuk DESC";
        } else if (filter != null && !filter.isEmpty() && !"Tampilkan Semua".equals(filter)) {
            sql += "WHERE t.status = ? ORDER BY t.tanggal_masuk DESC";
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            assert conn != null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                if (!"Tampilkan Semua Aktif".equals(filter) && filter != null && !filter.isEmpty()) {
                    ps.setString(1, filter);
                }
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    daftarTransaksi.add(new Transaksi(
                            rs.getInt("id_transaksi"),
                            rs.getString("nomor_nota"),
                            rs.getString("nama_pelanggan"),
                            rs.getString("status"),
                            rs.getString("estimasi"),
                            rs.getString("masuk"),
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
        btnAksiCuci.setVisible(false);
        btnAksiKering.setVisible(false);
        btnAksiSetrika.setVisible(false);
        btnAksiSiap.setVisible(false);
        btnAksiSelesai.setVisible(false);
        switch (status) {
            case "Diterima":
                btnAksiCuci.setVisible(true);
                break;
            case "Dicuci":
                btnAksiKering.setVisible(true);
                break;
            case "Dikeringkan":
                btnAksiSetrika.setVisible(true);
                break;
            case "Disetrika":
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

        String sql = "UPDATE transaksi SET status = ?";
        if ("Selesai".equals(statusBaru)) {
            sql += ", tanggal_diambil = NOW()";
        }
        sql += " WHERE id_transaksi = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            assert conn != null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, statusBaru);
                ps.setInt(2, transaksiTerpilih.getIdTransaksi());
                ps.executeUpdate();
                tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Status order " + transaksiTerpilih.getNomorNota() + " berhasil diupdate ke: " + statusBaru);
                handleRefreshTabel(null);
                resetDetailPanel();

            }
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal update status: " + e.getMessage());
        }
    }

    @FXML
    void handleOrderBaru(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("new-order-view.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Terima Laundry Baru");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            handleRefreshTabel(null);

        } catch (IOException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal membuka form order baru: " + e.getMessage());
        }
    }

    @FXML
    void handleExportCSV(ActionEvent event) {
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
    void handleImportPelanggan(ActionEvent event) {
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
             Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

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

        } catch (IOException | SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal Import", "Error saat membaca file: " + e.getMessage());
        }
    }

    @FXML
    void handleKeluar(ActionEvent event) {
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
    void handleCetakNota(ActionEvent event) {
        if (transaksiTerpilih == null) {
            tampilkanAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih order terlebih dahulu.");
            return;
        }
        cetakNotaTransaksi(transaksiTerpilih.getNomorNota());
    }

    private void cetakNotaTransaksi(String nomorNota) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            InputStream reportStream = getClass().getResourceAsStream("/com/laundry/laundryapplication/nota_pembayaran.jrxml");

            if (reportStream == null) {
                tampilkanAlert(Alert.AlertType.ERROR, "Error", "File desain nota tidak ditemukan!");
                return;
            }

            JasperDesign jasperDesign = JRXmlLoader.load(reportStream);
            JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("nomorNota", nomorNota);

            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, conn);

            JasperViewer.viewReport(jasperPrint, false);

        } catch (Exception e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Gagal Mencetak", "Terjadi kesalahan saat mencetak nota: " + e.getMessage());
        }
    }

    @FXML
    void handleHapusTransaksi(ActionEvent event) {
        if (transaksiTerpilih == null) {
            tampilkanAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih data yang ingin dihapus terlebih dahulu.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Hapus");
        alert.setHeaderText("Hapus Transaksi?");
        alert.setContentText("Apakah Anda yakin ingin menghapus data nota: " + transaksiTerpilih.getNomorNota() + "?");

        java.util.Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            deleteTransaksi(transaksiTerpilih.getIdTransaksi());
        }
    }

    private void deleteTransaksi(int idTransaksi) {
        String sql = "DELETE FROM transaksi WHERE id_transaksi = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            assert conn != null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idTransaksi);
                int rowsAffected = ps.executeUpdate();

                if (rowsAffected > 0) {
                    tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Data berhasil dihapus.");
                    handleRefreshTabel(null);
                    resetDetailPanel();
                } else {
                    tampilkanAlert(Alert.AlertType.ERROR, "Gagal", "Data tidak ditemukan atau gagal dihapus.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Database Error", "Gagal menghapus data: " + e.getMessage());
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
    void handleMenuPelanggan(ActionEvent event) {
        tampilkanAlert(Alert.AlertType.INFORMATION, "Data Pelanggan", "Menu Manajemen Pelanggan akan segera tersedia.");
    }

    @FXML
    void handleMenuLayanan(ActionEvent event) {
        tampilkanAlert(Alert.AlertType.INFORMATION, "Data Layanan", "Menu Manajemen Layanan & Harga akan segera tersedia.");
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


}