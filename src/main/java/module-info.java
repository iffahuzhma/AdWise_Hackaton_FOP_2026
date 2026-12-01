module com.example.adwise_hackaton_fop_2026 {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.adwise_hackaton_fop_2026 to javafx.fxml;
    exports com.example.adwise_hackaton_fop_2026;
}