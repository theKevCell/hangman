
package com.hangman.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.event.ActionEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class MenuController {

    // Botones del menú principal
    @FXML
    private javafx.scene.control.Button gameButton;

    @FXML
    private javafx.scene.control.Button historyButton;

    @FXML
    private javafx.scene.control.Button instructionButton;


    // Abrir la vista del juego
    @FXML
    private void openGame(ActionEvent event) {
        navigateTo("/com/hangman/view/game-view.fxml", event);
    }

    // Abrir la vista del historial
    @FXML
    private void openHistory(ActionEvent event) {
        navigateTo("/com/hangman/view/history-view.fxml", event);
    }

    // Abrir la vista de instrucciones
    @FXML
    private void openInstructions(ActionEvent event) {
        navigateTo("/com/hangman/view/instrucciones-view.fxml", event);
    }

    // Regresar al menú principal
    @FXML
    private void backToMenu(ActionEvent event) {
        navigateTo("/com/hangman/view/menu-view.fxml", event);
    }


    // Función para cambiar vista
    private void navigateTo(String viewPath, ActionEvent event) {

        try {

            // Buscar el archivo FXML
            URL resource = getClass().getResource(viewPath);

            if (resource == null) {
                throw new IOException(
                        "No se encontró el archivo: " + viewPath
                );
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();

            // Obtener la ventana desde el botón pulsado
            Node source = (Node) event.getSource();

            Stage stage = (Stage) source.getScene().getWindow();

            stage.getScene().setRoot(root);

        } catch (IOException | RuntimeException e) {

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error de navegación");
            alert.setHeaderText("No se pudo abrir la vista");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}
