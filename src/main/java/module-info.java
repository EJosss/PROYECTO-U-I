module com.padron {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;

    opens com.padron to javafx.fxml;
    opens com.padron.controller to javafx.fxml;
    opens com.padron.model to javafx.base;

    exports com.padron;
    exports com.padron.model;
    exports com.padron.controller;
    exports com.padron.service;
    exports com.padron.enums;
}
