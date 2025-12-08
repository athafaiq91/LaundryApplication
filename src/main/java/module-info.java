module com.laundry.laundryapplication {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jasperreports;
    requires java.desktop;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.fontawesome5;

    opens com.laundry.laundryapplication to javafx.fxml;
    exports com.laundry.laundryapplication;
}