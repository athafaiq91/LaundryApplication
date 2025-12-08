package com.laundry.laundryapplication;

import com.laundry.laundryapplication.model.Layanan;
import com.laundry.laundryapplication.model.Pelanggan;
import com.laundry.laundryapplication.utils.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;
import java.io.InputStream;

public class NewOrderController {
    @FXML
    private Button btnBatal;
    @FXML
    private ComboBox<Layanan> comboLayanan;
    @FXML
    private ComboBox<Pelanggan> comboPelanggan;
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

    private final ObservableList<Pelanggan> daftarPelanggan = FXCollections.observableArrayList();
    private final ObservableList<Layanan> daftarLayanan = FXCollections.observableArrayList();
    private Layanan layananTerpilih;

    @FXML
    public void initialize() {
        loadPelanggan();
        FilteredList<Pelanggan> filteredPelanggan = new FilteredList<>(daftarPelanggan, _ -> true);
        comboPelanggan.setItems(filteredPelanggan);
        comboPelanggan.setEditable(true);
        comboPelanggan.setConverter(new StringConverter<>() {
            @Override
            public String toString(Pelanggan pelanggan) {
                return (pelanggan != null) ? pelanggan.toString() : "";
            }

            @Override
            public Pelanggan fromString(String string) {
                return comboPelanggan.getItems().stream()
                        .filter(p -> p.toString().equals(string))
                        .findFirst()
                        .orElse(null);
            }
        });
        comboPelanggan.getEditor().textProperty().addListener((_, _, newValue) -> {
            final TextField editor = comboPelanggan.getEditor();
            final Pelanggan selected = comboPelanggan.getSelectionModel().getSelectedItem();

            if (selected != null && editor.getText().equals(selected.toString())) {
                return;
            }

            javafx.application.Platform.runLater(() -> {
                if (newValue == null || newValue.isEmpty()) {
                    filteredPelanggan.setPredicate(_ -> true);
                } else {
                    String lowerVal = newValue.toLowerCase();
                    filteredPelanggan.setPredicate(p -> p.toString().toLowerCase().contains(lowerVal));
                }

                if (!filteredPelanggan.isEmpty() && !comboPelanggan.isShowing()) {
                    comboPelanggan.show();
                }
            });
        });

        loadLayanan();

        fieldBerat.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            if (newText.matches("\\d*(\\.\\d*)?")) {
                return change;
            }
            return null;
        }));
    }

    private void loadPelanggan() {
        daftarPelanggan.clear();
        String sql = "SELECT * FROM pelanggan ORDER BY nama_pelanggan";
        try (Connection conn = DatabaseConnection.getConnection()) {
            assert conn != null;
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftarPelanggan.add(new Pelanggan(
                            rs.getInt("id_pelanggan"),
                            rs.getString("nama_pelanggan"),
                            rs.getString("no_telepon")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Database Error", "Gagal memuat data pelanggan.");
        }
    }

    private void loadLayanan() {
        daftarLayanan.clear();
        String sql = "SELECT * FROM layanan ORDER BY harga_per_kilo DESC";
        try (Connection conn = DatabaseConnection.getConnection()) {
            assert conn != null;
            try (PreparedStatement ps = conn.prepareStatement(sql);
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
            }
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Database Error", "Gagal memuat data layanan.");
        }
    }

    @FXML
    void handleBeratChange() {
        calculateTotal();
    }

    @FXML
    void handleLayananChange() {
        layananTerpilih = comboLayanan.getSelectionModel().getSelectedItem();
        if (layananTerpilih != null) {
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
            currencyFormat.setMaximumFractionDigits(0);
            labelHargaPerKilo.setText(currencyFormat.format(layananTerpilih.getHargaPerKilo()));
            labelEstimasi.setText(layananTerpilih.getEstimasiHari() + " hari");
            calculateTotal();
        }
    }

    private void calculateTotal() {
        if (layananTerpilih == null || fieldBerat.getText().isEmpty()) {
            labelTotalHarga.setText("Rp 0");
            return;
        }
        try {
            double berat = Double.parseDouble(fieldBerat.getText());
            double total = berat * layananTerpilih.getHargaPerKilo();
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
            currencyFormat.setMaximumFractionDigits(0);
            labelTotalHarga.setText(currencyFormat.format(total));
        } catch (NumberFormatException e) {
            labelTotalHarga.setText("Rp 0");
        }
    }

    @FXML
    void handlePelangganBaru() {
        TextInputDialog dialogNama = new TextInputDialog();
        dialogNama.setTitle("Pelanggan Baru");
        dialogNama.setHeaderText("Masukkan Nama Pelanggan Baru:");
        dialogNama.setContentText("Nama:");

        Optional<String> hasilNama = dialogNama.showAndWait();
        hasilNama.ifPresent(nama -> {
            String cleanNama = nama.trim();
            if (cleanNama.isEmpty()) return;
            if (cleanNama.matches(".*\\d.*")) {
                tampilkanAlert(Alert.AlertType.WARNING, "Format Nama Salah",
                        "Nama pelanggan tidak boleh mengandung angka.");
                return;
            }
            TextInputDialog dialogTelp = new TextInputDialog();
            dialogTelp.setTitle("Pelanggan Baru");
            dialogTelp.setHeaderText("Masukkan No. Telepon untuk " + cleanNama + ":");
            dialogTelp.setContentText("No. HP:");

            Optional<String> hasilTelp = dialogTelp.showAndWait();
            hasilTelp.ifPresent(telp -> {
                String cleanTelp = telp.trim();
                if (cleanTelp.isEmpty()) return;
                if (!cleanTelp.startsWith("08")) {
                    tampilkanAlert(Alert.AlertType.WARNING, "Format Nomor Salah",
                            "Nomor HP harus diawali dengan '08'.\nContoh: 08123456789");
                    return;
                }

                if (!cleanTelp.matches("\\d+")) {
                    tampilkanAlert(Alert.AlertType.WARNING, "Format Nomor Salah",
                            "Nomor HP hanya boleh berisi angka.");
                    return;
                }

                if (cleanTelp.length() < 10) {
                    tampilkanAlert(Alert.AlertType.WARNING, "Format Nomor Salah",
                            "Nomor HP terlalu pendek (minimal 10 digit).");
                    return;
                }
                simpanPelangganBaru(cleanNama, cleanTelp);
            });
        });
    }

    private void simpanPelangganBaru(String nama, String telp) {
        String sql = "INSERT INTO pelanggan (nama_pelanggan, no_telepon) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            assert conn != null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nama);
                ps.setString(2, telp);
                ps.executeUpdate();

                loadPelanggan();
                for (Pelanggan p : daftarPelanggan) {
                    if (p.getNamaPelanggan().equals(nama) && p.toString().contains(telp)) {
                        comboPelanggan.getSelectionModel().select(p);
                        break;
                    }
                }
                tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Pelanggan baru berhasil ditambahkan!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal menyimpan pelanggan: " + e.getMessage());
        }
    }

    @FXML
    void handleSimpan() {
        Pelanggan p = comboPelanggan.getSelectionModel().getSelectedItem();

        if (p == null) {
            String textInput = comboPelanggan.getEditor().getText();
            if (textInput != null && !textInput.isEmpty()) {
                for(Pelanggan item : daftarPelanggan){
                    if(item.toString().equalsIgnoreCase(textInput) || item.getNamaPelanggan().equalsIgnoreCase(textInput)){
                        p = item;
                        break;
                    }
                }
            }
        }

        String beratStr = fieldBerat.getText();
        if (p == null || layananTerpilih == null || beratStr.isEmpty()) {
            tampilkanAlert(Alert.AlertType.WARNING, "Input Tidak Lengkap", "Pastikan Pelanggan (pilih dari list), Layanan, dan Berat sudah terisi.");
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

        double totalHarga = berat * layananTerpilih.getHargaPerKilo();
        String nomorNota = "LND-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        LocalDate estimasiSelesai = LocalDate.now().plusDays(layananTerpilih.getEstimasiHari());
        String catatan = fieldCatatan.getText();

        String sql = "INSERT INTO transaksi (nomor_nota, id_pelanggan, id_layanan, berat_kg, total_harga, estimasi_selesai, status, catatan, tanggal_masuk) " +
                "VALUES (?, ?, ?, ?, ?, ?, 'Diterima', ?, NOW())";

        try (Connection conn = DatabaseConnection.getConnection()) {
            assert conn != null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nomorNota);
                ps.setInt(2, p.getIdPelanggan());
                ps.setInt(3, layananTerpilih.getIdLayanan());
                ps.setDouble(4, berat);
                ps.setDouble(5, totalHarga);
                ps.setDate(6, java.sql.Date.valueOf(estimasiSelesai));
                ps.setString(7, catatan);
                ps.executeUpdate();

                tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Order berhasil disimpan! Nota akan segera dicetak.");
                cetakNotaTransaksi(nomorNota);
                handleBatal();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Database Error", "Gagal menyimpan order: " + e.getMessage());
        }
    }

    private void cetakNotaTransaksi(String nomorNota) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            InputStream reportStream = getClass().getResourceAsStream("nota-pembayaran.jrxml");
            if (reportStream == null) {
                reportStream = getClass().getResourceAsStream("/com/laundry/laundryapplication/nota-pembayaran.jrxml");
            }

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
    void handleBatal() {
        Stage stage = (Stage) btnBatal.getScene().getWindow();
        stage.close();
    }

    private void tampilkanAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}