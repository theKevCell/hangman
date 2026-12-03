module com.hangman {
    requires javafx.controls;
    requires javafx.fxml;
    requires jdk.compiler;

    opens com.hangman to javafx.fxml;
    exports com.hangman;
    exports com.hangman.model;
    opens com.hangman.model to javafx.fxml;
    exports com.hangman.persistence;
    opens com.hangman.persistence to javafx.fxml;
    opens com.hangman.controller to javafx.fxml;
}