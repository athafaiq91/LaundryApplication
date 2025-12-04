module com.laundry.laundryapplication {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jasperreports;
    requires java.desktop;


    opens com.laundry.laundryapplication to javafx.fxml;
    exports com.laundry.laundryapplication;
}