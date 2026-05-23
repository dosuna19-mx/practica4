module org.example.matchnumber {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.matchnumber to javafx.fxml;
    exports org.example.matchnumber;
}