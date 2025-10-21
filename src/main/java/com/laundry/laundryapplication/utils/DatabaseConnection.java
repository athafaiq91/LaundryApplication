package com.laundry.laundryapplication.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/db_laundry";
    private static final String USER = "root"; // Ganti dengan username MySQL Anda
    private static final String PASSWORD = ""; // Ganti dengan password MySQL Anda

    public static Connection getConnection() {
        try {
            // Opsional, driver modern biasanya terdeteksi otomatis
            // Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            // Dalam aplikasi nyata, tampilkan Alert error
            System.err.println("Koneksi database gagal: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
