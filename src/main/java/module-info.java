module cl.duoc.inmobiliaria {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires java.sql;
    requires java.desktop;

    opens cl.duoc.inmobiliaria to javafx.fxml;
    exports cl.duoc.inmobiliaria;

    opens cl.duoc.inmobiliaria.controller to javafx.fxml;
    exports cl.duoc.inmobiliaria.controller;

    opens cl.duoc.inmobiliaria.model to javafx.fxml;
    exports cl.duoc.inmobiliaria.model;
}