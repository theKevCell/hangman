package com.hangman.controller;

import com.hangman.model.HistoryEntry;
import com.hangman.persistence.HistoryFileRepository;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.io.IOException;
import java.net.URL;
import java.util.List;


//Controlador de la vista de historial
public class HistoryController {

    private static final String MENU_VIEW = "/com/hangman/view/menu-view.fxml";

    @FXML private TableView<HistoryEntry> historyTable;
    @FXML private TableColumn<HistoryEntry, String> playerColumn;
    @FXML private TableColumn<HistoryEntry, String> wordColumn;
    @FXML private TableColumn<HistoryEntry, String> resultColumn;
    @FXML private TableColumn<HistoryEntry, Number> errorsColumn;
    @FXML private Label labelHistoryMessage;
    @FXML private Button backButton;

    private final HistoryFileRepository historyRepository = new HistoryFileRepository();

    @FXML
    public void initialize() {
        // Se usan lambdas (y no PropertyValueFactory) para no depender de reflexión
        // sobre com.hangman.model, que el module-info solo abre a javafx.fxml.
        playerColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getPlayerName()));
        wordColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getSecretWord()));
        resultColumn.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue().getResult()));
        errorsColumn.setCellValueFactory(cell -> new ReadOnlyIntegerWrapper(cell.getValue().getErrors()));

        backButton.setOnAction(event -> goBackToMenu());
        backButton.setFocusTraversable(false);

        loadHistory();
    }

    // Lee el archivo y refresca la tabla y el mensaje
    private void loadHistory() {
        try {
            List<HistoryEntry> entries = historyRepository.findAll();

            if (entries.isEmpty()) {
                // findAll() devuelve lista vacía si historial.txt aún no existe
                historyTable.setItems(FXCollections.observableArrayList());
                labelHistoryMessage.setText("No hay partidas guardadas.");
                return;
            }

            // Se invierte para mostrar primero la partida más reciente
            ObservableList<HistoryEntry> newestFirst = FXCollections.observableArrayList(entries);
            FXCollections.reverse(newestFirst);
            historyTable.setItems(newestFirst);
            labelHistoryMessage.setText("Partidas guardadas: " + entries.size());

        } catch (IOException e) {
            historyTable.setItems(FXCollections.observableArrayList());
            labelHistoryMessage.setText("No se pudo leer el historial.");
            showAlert(Alert.AlertType.ERROR, "Error al leer el historial", e.getMessage());
        } catch (RuntimeException e) {
            // Línea con formato inválido en historial.txt
            historyTable.setItems(FXCollections.observableArrayList());
            labelHistoryMessage.setText("El historial tiene registros con formato inválido.");
            showAlert(Alert.AlertType.ERROR, "Historial corrupto", e.getMessage());
        }
    }

    private void goBackToMenu() {
        try {
            URL resource = getClass().getResource(MENU_VIEW);
            if (resource == null) {
                throw new IOException("No se encontró el archivo: " + MENU_VIEW);
            }
            Parent root = new FXMLLoader(resource).load();
            backButton.getScene().setRoot(root);
        } catch (IOException | RuntimeException e) {
            showAlert(Alert.AlertType.ERROR, "Error de navegación", e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
