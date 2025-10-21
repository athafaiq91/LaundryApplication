package com.laundry.laundryapplication;

import com.laundry.laundryapplication.model.Layanan;
import com.laundry.laundryapplication.model.Pelanggan;
import com.laundry.laundryapplication.utils.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID; // Untuk membuat nomor nota unik

public class NewOrderController {

    // --- Komponen FXML (Tipe data generik <?> sudah diperbaiki) ---
    @FXML
    private Button btnBatal;
    @FXML
    private Button btnPelangganBaru;
    @FXML
    private Button btnSimpan;

    @FXML
    private ComboBox<Layanan> comboLayanan; // <?> diganti <Layanan>
    @FXML
    private ComboBox<Pelanggan> comboPelanggan; // <?> diganti <Pelanggan>

    @FXML
    private TextField fieldBerat;
    @FXML
    private TextArea fieldCatatan;
    @FXML
    private Label labelEstimasi;
    @FXML
    private Label labelHargaPerKilo;
    @FXML
    private Label labelTotalHarga;

    // --- Variabel untuk data ---
    private ObservableList<Pelanggan> daftarPelanggan = FXCollections.observableArrayList();
    private ObservableList<Layanan> daftarLayanan = FXCollections.observableArrayList();
    private Layanan layananTerpilih; // Menyimpan layanan yang dipilih untuk kalkulasi

    /**
     * Method ini dipanggil otomatis setelah FXML dimuat.
     */
    @FXML
    public void initialize() {
        // 1. Muat data untuk ComboBox
        loadPelanggan();
        loadLayanan();

        // 2. Batasi fieldBerat agar hanya bisa diisi angka (user-friendly)
        fieldBerat.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            // Regex ini mengizinkan angka dan satu titik desimal
            if (newText.matches("\\d*(\\.\\d*)?")) {
                return change;
            }
            return null; // Tolak perubahan jika tidak valid
        }));
    }

    /**
     * Mengambil data dari tabel `pelanggan` dan dimasukkan ke ComboBox
     */
    private void loadPelanggan() {
        daftarPelanggan.clear();
        String sql = "SELECT * FROM pelanggan ORDER BY nama_pelanggan";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftarPelanggan.add(new Pelanggan(
                        rs.getInt("id_pelanggan"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("no_telepon")
                ));
            }
            comboPelanggan.setItems(daftarPelanggan);

        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Database Error", "Gagal memuat data pelanggan.");
        }
    }

    /**
     * Mengambil data dari tabel `layanan` dan dimasukkan ke ComboBox
     */
    private void loadLayanan() {
        daftarLayanan.clear();
        String sql = "SELECT * FROM layanan ORDER BY nama_layanan";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftarLayanan.add(new Layanan(
                        rs.getInt("id_layanan"),
                        rs.getString("nama_layanan"),
                        rs.getDouble("harga_per_kilo"),
                        rs.getInt("estimasi_hari")
                ));
            }
            comboLayanan.setItems(daftarLayanan);

        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Database Error", "Gagal memuat data layanan.");
        }
    }

    /**
     * Dipanggil saat pengguna mengubah berat.
     * Langsung memanggil kalkulasi total.
     */
    @FXML
    void handleBeratChange(KeyEvent event) {
        calculateTotal();
    }

    /**
     * Dipanggil saat pengguna memilih layanan.
     * Mengupdate label harga, estimasi, dan total.
     */
    @FXML
    void handleLayananChange(ActionEvent event) {
        layananTerpilih = comboLayanan.getSelectionModel().getSelectedItem();
        if (layananTerpilih != null) {
            labelHargaPerKilo.setText("Rp " + String.format("%.0f", layananTerpilih.getHargaPerKilo()));
            labelEstimasi.setText(layananTerpilih.getEstimasiHari() + " hari");
            calculateTotal(); // Hitung ulang total jika berat sudah terisi
        }
    }

    /**
     * Mengkalkulasi total harga = berat * harga_per_kilo
     */
    private void calculateTotal() {
        if (layananTerpilih == null || fieldBerat.getText().isEmpty()) {
            labelTotalHarga.setText("Rp 0");
            return;
        }

        try {
            double berat = Double.parseDouble(fieldBerat.getText());
            double total = berat * layananTerpilih.getHargaPerKilo();
            // Format "Rp 16000" tanpa desimal
            labelTotalHarga.setText("Rp " + String.format("%.0f", total));
        } catch (NumberFormatException e) {
            labelTotalHarga.setText("Rp 0"); // Jika input berat tidak valid (cth: "3.")
        }
    }

    /**
     * Membuka dialog untuk menambah pelanggan baru (sesuai FXML)
     */
    @FXML
    void handlePelangganBaru(ActionEvent event) {
        // Cara simpel tanpa FXML baru: pakai TextInputDialog
        TextInputDialog dialogNama = new TextInputDialog();
        dialogNama.setTitle("Pelanggan Baru");
        dialogNama.setHeaderText("Masukkan Nama Pelanggan Baru:");
        dialogNama.setContentText("Nama:");

        Optional<String> hasilNama = dialogNama.showAndWait();

        // Jika pengguna memasukkan nama dan klik OK
        hasilNama.ifPresent(nama -> {
            if (nama.trim().isEmpty()) return; // Jangan simpan jika kosong

            TextInputDialog dialogTelp = new TextInputDialog();
            dialogTelp.setTitle("Pelanggan Baru");
            dialogTelp.setHeaderText("Masukkan No. Telepon untuk " + nama + ":");
            dialogTelp.setContentText("No. HP:");

            Optional<String> hasilTelp = dialogTelp.showAndWait();
            hasilTelp.ifPresent(telp -> {
                if (telp.trim().isEmpty()) return; // Jangan simpan jika kosong
                simpanPelangganBaru(nama, telp);
            });
        });
    }

    private void simpanPelangganBaru(String nama, String telp) {
        String sql = "INSERT INTO pelanggan (nama_pelanggan, no_telepon) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nama);
            ps.setString(2, telp);
            ps.executeUpdate();

            // Muat ulang ComboBox pelanggan
            loadPelanggan();

            // Otomatis pilih pelanggan yang baru dibuat
            for (Pelanggan p : daftarPelanggan) {
                if (p.getNamaPelanggan().equals(nama) && p.toString().contains(telp)) {
                    comboPelanggan.getSelectionModel().select(p);
                    break;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal menyimpan pelanggan: " + e.getMessage());
        }
    }

    /**
     * Menyimpan order baru ke database
     */
    @FXML
    void handleSimpan(ActionEvent event) {
        // 1. Validasi Input
        Pelanggan p = comboPelanggan.getSelectionModel().getSelectedItem();
        // layananTerpilih sudah di-set di handleLayananChange
        String beratStr = fieldBerat.getText();

        if (p == null || layananTerpilih == null || beratStr.isEmpty()) {
            tampilkanAlert(Alert.AlertType.WARNING, "Input Tidak Lengkap", "Pastikan Pelanggan, Layanan, dan Berat sudah terisi.");
            return;
        }

        double berat;
        try {
            berat = Double.parseDouble(beratStr);
            if (berat <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            tampilkanAlert(Alert.AlertType.ERROR, "Input Salah", "Berat harus lebih besar dari 0.");
            return;
        }

        // 2. Siapkan data untuk INSERT
        double totalHarga = berat * layananTerpilih.getHargaPerKilo();
        // Buat nomor nota unik, cth: LND-5A1B3C
        String nomorNota = "LND-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        LocalDate estimasiSelesai = LocalDate.now().plusDays(layananTerpilih.getEstimasiHari());
        String catatan = fieldCatatan.getText();

        // 3. Eksekusi SQL
        String sql = "INSERT INTO transaksi (nomor_nota, id_pelanggan, id_layanan, berat_kg, total_harga, estimasi_selesai, status, catatan, tanggal_masuk) " +
                "VALUES (?, ?, ?, ?, ?, ?, 'Diterima', ?, NOW())";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nomorNota);
            ps.setInt(2, p.getIdPelanggan());
            ps.setInt(3, layananTerpilih.getIdLayanan());
            ps.setDouble(4, berat);
            ps.setDouble(5, totalHarga);
            ps.setDate(6, java.sql.Date.valueOf(estimasiSelesai));
            ps.setString(7, catatan);

            ps.executeUpdate();

            tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Order baru berhasil disimpan dengan nomor nota: " + nomorNota);

            // Tutup jendela
            handleBatal(null); // Panggil handleBatal untuk menutup

        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Database Error", "Gagal menyimpan order: " + e.getMessage());
        }
    }

    /**
     * Menutup jendela form
     */
    @FXML
    void handleBatal(ActionEvent event) {
        // Dapatkan stage (jendela) dari tombol
        Stage stage = (Stage) btnBatal.getScene().getWindow();
        stage.close();
    }

    // Fungsi helper untuk menampilkan dialog
    private void tampilkanAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}