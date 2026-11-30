module com.miprimerproyecto.distribuidorarya {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.miprimerproyecto.distribuidorarya to javafx.fxml;
    exports com.miprimerproyecto.distribuidorarya;
}