module be.esi.lexandria.lexandria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens be.esi.lexandria to javafx.fxml;
    exports be.esi.lexandria;
}