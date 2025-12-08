package com.laundry.laundryapplication;

import com.laundry.laundryapplication.model.Layanan;
import com.laundry.laundryapplication.utils.DatabaseConnection;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

public class LayananController {
    @FXML private TableView<Layanan> tabelLayanan;
    @FXML private TableColumn<Layanan, Integer> colID;
    @FXML private TableColumn<Layanan, String> colNama;
    @FXML private TableColumn<Layanan, Double> colHarga;
    @FXML private TableColumn<Layanan, Integer> colEstimasi;

    private final ObservableList<Layanan> listLayanan = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colID.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getIdLayanan()).asObject());
        colNama.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNamaLayanan()));
        colHarga.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getHargaPerKilo()).asObject());
        colEstimasi.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getEstimasiHari()).asObject());
        colHarga.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(NumberFormat.getCurrencyInstance(Locale.of("id", "ID")).format(item));
                }
            }
        });

        loadData();
    }

    private void loadData() {
        listLayanan.clear();
        String sql = "SELECT * FROM layanan ORDER BY id_layanan ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                listLayanan.add(new Layanan(
                        rs.getInt("id_layanan"),
                        rs.getString("nama_layanan"),
                        rs.getDouble("harga_per_kilo"),
                        rs.getInt("estimasi_hari")
                ));
            }
            tabelLayanan.setItems(listLayanan);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleTambah() {
        showDialog(null);
    }

    @FXML
    void handleEdit() {
        Layanan selected = tabelLayanan.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Pilih layanan yang ingin diedit.");
            return;
        }
        showDialog(selected);
    }

    @FXML
    void handleHapus() {
        Layanan selected = tabelLayanan.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Pilih data yang ingin dihapus.");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Hapus layanan " + selected.toString() + "?");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM layanan WHERE id_layanan=?")) {
                ps.setInt(1, selected.getIdLayanan());
                ps.executeUpdate();
                loadData();
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Gagal hapus: " + e.getMessage());
            }
        }
    }

    private void showDialog(Layanan existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Tambah Layanan" : "Edit Layanan");

        ButtonType btnSimpan = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSimpan, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField namaField = new TextField();
        TextField hargaField = new TextField();
        TextField estimasiField = new TextField();

        if (existing != null) {
            namaField.setText(existing.getNamaLayanan());
            hargaField.setText(String.valueOf((int)existing.getHargaPerKilo()));
            estimasiField.setText(String.valueOf(existing.getEstimasiHari()));
        }

        grid.add(new Label("Nama Layanan:"), 0, 0);
        grid.add(namaField, 1, 0);
        grid.add(new Label("Harga per Kg (Rp):"), 0, 1);
        grid.add(hargaField, 1, 1);
        grid.add(new Label("Estimasi (Hari):"), 0, 2);
        grid.add(estimasiField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        final Button btnOk = (Button) dialog.getDialogPane().lookupButton(btnSimpan);
        btnOk.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String nama = namaField.getText().trim();
            String hargaStr = hargaField.getText().trim();
            String estStr = estimasiField.getText().trim();

            if (nama.isEmpty() || hargaStr.isEmpty() || estStr.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Semua field harus diisi!");
                event.consume();
                return;
            }

            try {
                double harga = Double.parseDouble(hargaStr);
                int estimasi = Integer.parseInt(estStr);

                try (Connection conn = DatabaseConnection.getConnection()) {
                    if (existing == null) {
                        PreparedStatement ps = conn.prepareStatement("INSERT INTO layanan (nama_layanan, harga_per_kilo, estimasi_hari) VALUES (?, ?, ?)");
                        ps.setString(1, nama);
                        ps.setDouble(2, harga);
                        ps.setInt(3, estimasi);
                        ps.executeUpdate();
                    } else {
                        PreparedStatement ps = conn.prepareStatement("UPDATE layanan SET nama_layanan=?, harga_per_kilo=?, estimasi_hari=? WHERE id_layanan=?");
                        ps.setString(1, nama);
                        ps.setDouble(2, harga);
                        ps.setInt(3, estimasi);
                        ps.setInt(4, existing.getIdLayanan());
                        ps.executeUpdate();
                    }
                    loadData();
                }
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.WARNING, "Harga dan Estimasi harus berupa angka!");
                event.consume();
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Error Database: " + e.getMessage());
            }
        });

        dialog.showAndWait();
    }

    private void showAlert(Alert.AlertType type, String msg) {
        Alert alert = new Alert(type);
        alert.setContentText(msg);
        alert.show();
    }
}