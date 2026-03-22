module org.example.losalerces {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires opencv;
    requires java.desktop;
    requires javafx.swing;
    requires com.github.librepdf.openpdf;
    requires javafx.graphics;
    requires java.sql;

    opens org.example.losalerces to javafx.fxml;
    exports org.example.losalerces;
    exports org.example.losalerces.model;
    opens org.example.losalerces.model to javafx.fxml;
}