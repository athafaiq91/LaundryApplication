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
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MainController {

    // --- Komponen FXML Sisi Kiri (Tabel) ---
    // Tipe generik <?> diganti dengan <String>
    @FXML
    private ComboBox<String> comboFilterStatus;

    // Tipe generik <?> diganti dengan <Transaksi>
    @FXML
    private TableView<Transaksi> tabelOrder;

    // Tipe generik <?, ?> diganti dengan <Transaksi, TipeDataKolom>
    @FXML
    private TableColumn<Transaksi, String> colStatus;
    @FXML
    private TableColumn<Transaksi, String> colNomorNota;
    @FXML
    private TableColumn<Transaksi, String> colPelanggan;
    @FXML
    private TableColumn<Transaksi, String> colEstimasi;
    @FXML
    private TableColumn<Transaksi, Double> colTotal; // Kolom total harganya Double
    @FXML
    private TableColumn<Transaksi, String> colTglMasuk;

    // --- Komponen FXML Sisi Kanan (Detail & Aksi) ---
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
    private VBox panelDetail; // Tidak terpakai di logika, tapi ada di FXML

    // --- Menu Item ---
    @FXML
    private MenuItem menuLaporan;
    @FXML
    private MenuItem menuLayanan;
    @FXML
    private MenuItem menuPelanggan;

    // --- Variabel untuk data ---
    // Data list untuk tabel
    private ObservableList<Transaksi> daftarTransaksi = FXCollections.observableArrayList();
    // Menyimpan order yang sedang dipilih
    private Transaksi transaksiTerpilih;

    /**
     * Method ini dipanggil otomatis setelah FXML dimuat.
     * Ini adalah tempat untuk setup awal.
     */
    @FXML
    public void initialize() {
        // 1. Setup kolom tabel agar terhubung dengan properti di Transaksi.java
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colNomorNota.setCellValueFactory(new PropertyValueFactory<>("nomorNota"));
        colPelanggan.setCellValueFactory(new PropertyValueFactory<>("namaPelanggan"));
        colEstimasi.setCellValueFactory(new PropertyValueFactory<>("estimasiSelesai"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalHarga"));
        colTglMasuk.setCellValueFactory(new PropertyValueFactory<>("tanggalMasuk"));

        // 2. Setup filter
        comboFilterStatus.setItems(FXCollections.observableArrayList(
                "Tampilkan Semua Aktif", "Diterima", "Dicuci", "Dikeringkan", "Disetrika", "Siap Diambil", "Selesai"
        ));
        comboFilterStatus.setValue("Tampilkan Semua Aktif");
        // Tambahkan listener untuk filter
        comboFilterStatus.setOnAction(event -> handleRefreshTabel(null)); // Panggil refresh saat filter diubah

        // 3. Setup listener untuk seleksi tabel (ini kuncinya)
        tabelOrder.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> tampilkanDetail(newValue)
        );

        // 4. Sembunyikan panel detail di awal
        resetDetailPanel();

        // 5. Muat data saat aplikasi pertama kali dibuka
        handleRefreshTabel(null); // Panggil dengan ActionEvent null
    }

    /**
     * Memuat ulang data dari database ke tabel
     */
    @FXML
    void handleRefreshTabel(ActionEvent event) {
        daftarTransaksi.clear();
        String filter = comboFilterStatus.getValue();

        // Query dasar
        String sql = "SELECT t.id_transaksi, t.nomor_nota, p.nama_pelanggan, t.status, " +
                "DATE_FORMAT(t.estimasi_selesai, '%d-%m-%Y') as estimasi, " +
                "DATE_FORMAT(t.tanggal_masuk, '%d-%m-%Y %H:%i') as masuk, t.total_harga " +
                "FROM transaksi t " +
                "JOIN pelanggan p ON t.id_pelanggan = p.id_pelanggan ";

        // Tambahkan filter
        if ("Tampilkan Semua Aktif".equals(filter)) {
            sql += "WHERE t.status != 'Selesai' ORDER BY t.tanggal_masuk DESC";
        } else if (filter != null && !filter.isEmpty() && !"Tampilkan Semua".equals(filter)) { // Asumsi "Tampilkan Semua" = "Semua Aktif"
            sql += "WHERE t.status = ? ORDER BY t.tanggal_masuk DESC";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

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
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Database Error", "Gagal memuat data transaksi: " + e.getMessage());
        }
    }

    /**
     * Menampilkan detail order yang dipilih di panel kanan
     */
    private void tampilkanDetail(Transaksi transaksi) {
        transaksiTerpilih = transaksi;

        if (transaksi == null) {
            resetDetailPanel();
            return;
        }

        // Tampilkan panel detail, sembunyikan instruksi
        labelInstruksi.setVisible(false);
        detailKonten.setVisible(true);

        // Isi data
        detailNomorNota.setText(transaksi.getNomorNota());
        detailPelanggan.setText(transaksi.getNamaPelanggan());
        detailStatus.setText(transaksi.getStatus());

        // Atur tombol aksi berdasarkan status
        updateAksiButtons(transaksi.getStatus());
    }

    /**
     * Mengatur tombol mana yang boleh tampil berdasarkan status saat ini
     */
    private void updateAksiButtons(String status) {
        // Sembunyikan semua dulu
        btnAksiCuci.setVisible(false);
        btnAksiKering.setVisible(false);
        btnAksiSetrika.setVisible(false);
        btnAksiSiap.setVisible(false);
        btnAksiSelesai.setVisible(false);

        // Tampilkan yang relevan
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
                // Tidak ada aksi
                break;
        }
    }

    /**
     * Mengembalikan panel kanan ke status awal
     */
    private void resetDetailPanel() {
        labelInstruksi.setVisible(true);
        detailKonten.setVisible(false);
        transaksiTerpilih = null;
        tabelOrder.getSelectionModel().clearSelection();
    }

    /**
     * Dipanggil oleh SEMUA tombol aksi (Mulai Cuci, Selesai Kering, dll)
     */
    @FXML
    void handleUpdateStatus(ActionEvent event) {
        if (transaksiTerpilih == null) return;

        // Dapatkan status baru dari "userData" yang kita set di FXML
        Button clickedButton = (Button) event.getSource();
        String statusBaru = (String) clickedButton.getUserData();

        String sql = "UPDATE transaksi SET status = ?";
        // Jika status baru adalah "Selesai", update juga tanggal diambil
        if ("Selesai".equals(statusBaru)) {
            sql += ", tanggal_diambil = NOW()";
        }
        sql += " WHERE id_transaksi = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, statusBaru);
            ps.setInt(2, transaksiTerpilih.getIdTransaksi());
            ps.executeUpdate();

            // Tampilkan notifikasi sukses
            tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Status order " + transaksiTerpilih.getNomorNota() + " berhasil diupdate ke: " + statusBaru);

            // Muat ulang data tabel dan reset panel
            handleRefreshTabel(null);
            resetDetailPanel();

        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal update status: " + e.getMessage());
        }
    }

    /**
     * Membuka jendela "Order Baru"
     */
    @FXML
    void handleOrderBaru(ActionEvent event) {
        try {
            // Muat FXML untuk jendela baru
            FXMLLoader loader = new FXMLLoader(getClass().getResource("NewOrderView.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Terima Laundry Baru");
            stage.setScene(new Scene(root));

            // Modality.APPLICATION_MODAL artinya jendela utama tidak bisa diklik
            // sebelum jendela baru ini ditutup
            stage.initModality(Modality.APPLICATION_MODAL);

            // Tampilkan dan tunggu sampai ditutup
            stage.showAndWait();

            // Setelah jendela ditutup, refresh tabel utama
            handleRefreshTabel(null);

        } catch (IOException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal membuka form order baru: " + e.getMessage());
        }
    }

    @FXML
    void handleCetakNota(ActionEvent event) {
        if (transaksiTerpilih == null) {
            tampilkanAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih order terlebih dahulu.");
            return;
        }
        // Logika untuk cetak nota (misal pakai JasperReports)
        tampilkanAlert(Alert.AlertType.INFORMATION, "Info", "Fitur Cetak Nota untuk " + transaksiTerpilih.getNomorNota() + " belum diimplementasi.");
    }

    // Fungsi helper untuk menampilkan dialog
    private void tampilkanAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Anda bisa tambahkan method untuk menu item di sini
    // @FXML
    // void handleMenuPelanggan(ActionEvent event) { ... }

    // @FXML
    // void handleMenuLayanan(ActionEvent event) { ... }
}
