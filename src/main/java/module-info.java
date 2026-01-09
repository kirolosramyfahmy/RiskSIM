module com.risksim {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.annotation;
    requires com.fasterxml.jackson.datatype.jsr310;

    opens com.risksim to javafx.fxml;
    opens com.risksim.controller to javafx.fxml;
    opens com.risksim.model to com.fasterxml.jackson.databind, javafx.base;

    exports com.risksim;
    exports com.risksim.model;
}
