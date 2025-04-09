module be.esi.lexandria.lexandria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.fasterxml.jackson.databind;
    requires tess4j;
    requires opencv;
    requires java.desktop;

    opens be.esi.lexandria to javafx.fxml;
    exports be.esi.lexandria;
}