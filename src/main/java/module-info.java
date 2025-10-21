module com.laundry.laundryapplication {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.laundry.laundryapplication to javafx.fxml;
    exports com.laundry.laundryapplication;
}