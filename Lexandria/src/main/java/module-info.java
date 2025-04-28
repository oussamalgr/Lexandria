module be.esi.lexandria.lexandria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.fasterxml.jackson.databind;
    requires tess4j;
    requires opencv;
    requires java.desktop;
    requires org.apache.commons.io;

    opens be.esi.lexandria to javafx.fxml;
    opens be.esi.lexandria.view to javafx.fxml;
    opens be.esi.lexandria.presenter to javafx.fxml;
    opens be.esi.lexandria.model.importer to javafx.fxml;

    exports be.esi.lexandria;
    opens be.esi.lexandria.model.repository to javafx.fxml;
}