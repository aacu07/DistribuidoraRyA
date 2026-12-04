module com.miprimerproyecto.distribuidorarya {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.miprimerproyecto.distribuidorarya to javafx.fxml;
    opens com.miprimerproyecto.distribuidorarya.controller to javafx.fxml;
    opens com.miprimerproyecto.distribuidorarya.model to javafx.base;

    exports com.miprimerproyecto.distribuidorarya;
}