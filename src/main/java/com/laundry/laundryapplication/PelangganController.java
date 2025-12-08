package com.laundry.laundryapplication;

import com.laundry.laundryapplication.model.Pelanggan;
import com.laundry.laundryapplication.utils.DatabaseConnection;
import javafx.beans.property.SimpleIntegerProperty;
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

public class PelangganController {
    @FXML private TableView<Pelanggan> tabelPelanggan;
    @FXML private TableColumn<Pelanggan, Integer> colID;
    @FXML private TableColumn<Pelanggan, String> colNama;
    @FXML private TableColumn<Pelanggan, String> colTelp;

    private final ObservableList<Pelanggan> listPelanggan = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colID.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getIdPelanggan()).asObject());
        colNama.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNamaPelanggan()));
        colTelp.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNoTelepon()));
        loadData();
    }

    private void loadData() {
        listPelanggan.clear();
        String sql = "SELECT * FROM pelanggan ORDER BY id_pelanggan DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                listPelanggan.add(new Pelanggan(
                        rs.getInt("id_pelanggan"),
                        rs.getString("nama_pelanggan"),
                        rs.getString("no_telepon")
                ));
            }
            tabelPelanggan.setItems(listPelanggan);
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
        Pelanggan selected = tabelPelanggan.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Pilih data pelanggan yang ingin diedit.");
            return;
        }
        showDialog(selected);
    }

    @FXML
    void handleHapus() {
        Pelanggan selected = tabelPelanggan.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Pilih data yang ingin dihapus.");
            return;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Hapus pelanggan " + selected.getNamaPelanggan() + "?");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("DELETE FROM pelanggan WHERE id_pelanggan=?")) {
                ps.setInt(1, selected.getIdPelanggan());
                ps.executeUpdate();
                loadData();
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Gagal hapus: " + e.getMessage());
            }
        }
    }

    private void showDialog(Pelanggan existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Tambah Pelanggan" : "Edit Pelanggan");

        ButtonType btnSimpan = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSimpan, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField namaField = new TextField();
        TextField hpField = new TextField();

        if (existing != null) {
            namaField.setText(existing.getNamaPelanggan());
            hpField.setText(getNoHpRaw(existing.getIdPelanggan()));
        }

        grid.add(new Label("Nama:"), 0, 0);
        grid.add(namaField, 1, 0);
        grid.add(new Label("No. HP:"), 0, 1);
        grid.add(hpField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        final Button btnOk = (Button) dialog.getDialogPane().lookupButton(btnSimpan);
        btnOk.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String nama = namaField.getText().trim();
            String hp = hpField.getText().trim();

            if (nama.isEmpty() || hp.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Semua field harus diisi!");
                event.consume();
                return;
            }
            if (nama.matches(".*\\d.*")) {
                showAlert(Alert.AlertType.WARNING, "Nama tidak boleh mengandung angka.");
                event.consume();
                return;
            }
            if (!hp.startsWith("08")) {
                showAlert(Alert.AlertType.WARNING, "No HP harus diawali '08'.");
                event.consume();
                return;
            }
            if (!hp.matches("\\d+")) {
                showAlert(Alert.AlertType.WARNING, "No HP hanya boleh angka.");
                event.consume();
                return;
            }
            if (hp.length() < 10) {
                showAlert(Alert.AlertType.WARNING, "No HP minimal 10 digit.");
                event.consume();
                return;
            }

            try (Connection conn = DatabaseConnection.getConnection()) {
                if (existing == null) {
                    PreparedStatement ps = conn.prepareStatement("INSERT INTO pelanggan (nama_pelanggan, no_telepon) VALUES (?, ?)");
                    ps.setString(1, nama);
                    ps.setString(2, hp);
                    ps.executeUpdate();
                } else {
                    PreparedStatement ps = conn.prepareStatement("UPDATE pelanggan SET nama_pelanggan=?, no_telepon=? WHERE id_pelanggan=?");
                    ps.setString(1, nama);
                    ps.setString(2, hp);
                    ps.setInt(3, existing.getIdPelanggan());
                    ps.executeUpdate();
                }
                loadData();
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Error Database: " + e.getMessage());
            }
        });

        dialog.showAndWait();
    }

    private String getNoHpRaw(int id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT no_telepon FROM pelanggan WHERE id_pelanggan=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("no_telepon");
        } catch (SQLException e) {}
        return "";
    }

    private void showAlert(Alert.AlertType type, String msg) {
        Alert alert = new Alert(type);
        alert.setContentText(msg);
        alert.show();
    }
}