package com.laundry.laundryapplication;

import com.laundry.laundryapplication.utils.DatabaseConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;

import java.io.InputStream;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class LaporanController {

    @FXML
    private DatePicker dateStart;

    @FXML
    private DatePicker dateEnd;

    @FXML
    void handleCetakLaporan(ActionEvent event) {
        LocalDate start = dateStart.getValue();
        LocalDate end = dateEnd.getValue();

        if (start == null || end == null) {
            tampilkanAlert(Alert.AlertType.WARNING, "Peringatan", "Harap pilih tanggal awal dan akhir.");
            return;
        }

        if (start.isAfter(end)) {
            tampilkanAlert(Alert.AlertType.WARNING, "Peringatan", "Tanggal awal tidak boleh lebih besar dari tanggal akhir.");
            return;
        }

        cetakJasperReport(start.toString(), end.toString());
    }

    private void cetakJasperReport(String startDate, String endDate) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                tampilkanAlert(Alert.AlertType.ERROR, "Error Database", "Gagal terhubung ke database.");
                return;
            }

            InputStream reportStream = getClass().getResourceAsStream("laporan-pendapatan.jrxml");
            if (reportStream == null) {
                tampilkanAlert(Alert.AlertType.ERROR, "Error File", "File laporan tidak ditemukan.");
                return;
            }

            JasperDesign jasperDesign = JRXmlLoader.load(reportStream);
            JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("startDate", startDate);
            parameters.put("endDate", endDate);

            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, conn);

            JasperViewer.viewReport(jasperPrint, false);

        } catch (Exception e) {
            e.printStackTrace();
            tampilkanAlert(Alert.AlertType.ERROR, "Error Report", "Gagal membuat laporan: " + e.getMessage());
        }
    }

    private void tampilkanAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}