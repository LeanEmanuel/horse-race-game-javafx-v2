module org.horseracegame {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.json;
    requires jdk.jdi;
    requires java.sql;

    opens org.horseracegame.controllers to javafx.fxml;
    exports org.horseracegame;
    exports org.horseracegame.controllers;
    exports org.horseracegame.exceptions;
    exports org.horseracegame.model.deck;
    exports org.horseracegame.model;
}