module com.miprimerproyecto.distribuidorarya {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.miprimerproyecto.distribuidorarya to javafx.fxml;
    exports com.miprimerproyecto.distribuidorarya;

    opens com.miprimerproyecto.distribuidorarya.controller to javafx.fxml;
    exports com.miprimerproyecto.distribuidorarya.controller;

    opens com.miprimerproyecto.distribuidorarya.model to javafx.base;
    exports com.miprimerproyecto.distribuidorarya.model;
}