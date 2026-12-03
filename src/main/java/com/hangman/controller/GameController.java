package com.hangman.controller;

import com.hangman.model.GameResult;
import com.hangman.model.GuessStatus;
import com.hangman.model.HangmanGame;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;

import java.io.IOException;
import java.net.URL;
import java.util.List;


public class GameController {

    private static final String MENU_VIEW = "/com/hangman/view/menu-view.fxml";

    // Número de reintentos para obtener una palabra que quepa en las casillas
    private static final int MAX_WORD_RETRIES = 30;

    // Componentes de la vista
    @FXML private Button newGameButton;
    @FXML private Button backButton;
    @FXML private TextField nameField;
    @FXML private Label labelIntentos;
    @FXML private Label labelHints;

    @FXML private Label labelLetter1;
    @FXML private Label labelLetter2;
    @FXML private Label labelLetter3;
    @FXML private Label labelLetter4;
    @FXML private Label labelLetter5;
    @FXML private Label labelLetter6;
    @FXML private Label labelLetter7;

    // Estado -
    private final HangmanGame game = new HangmanGame();
    private List<Label> letterLabels;

    // true solo cuando una partida se inició correctamente
    private boolean gameStarted = false;

    // Se registra en la Scene mientras esta vista esté en pantalla
    private final EventHandler<KeyEvent> keyTypedHandler = this::handleKeyTyped;

    @FXML
    public void initialize() {
        letterLabels = List.of(
                labelLetter1, labelLetter2, labelLetter3, labelLetter4,
                labelLetter5, labelLetter6, labelLetter7
        );

        newGameButton.setOnAction(event -> startNewGame());
        backButton.setOnAction(event -> goBackToMenu());
        nameField.setOnAction(event -> startNewGame()); // Enter dentro del campo también inicia


        newGameButton.setFocusTraversable(false);
        backButton.setFocusTraversable(false);

        newGameButton.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene != null) {
                oldScene.removeEventFilter(KeyEvent.KEY_TYPED, keyTypedHandler);
            }
            if (newScene != null) {
                newScene.addEventFilter(KeyEvent.KEY_TYPED, keyTypedHandler);
            }
        });
        Scene currentScene = newGameButton.getScene();
        if (currentScene != null) {
            currentScene.addEventFilter(KeyEvent.KEY_TYPED, keyTypedHandler);
        }

        showInitialState();
    }

    // Estado visual antes de empezar una partida
    private void showInitialState() {
        clearLetterBoxes();
        labelIntentos.setText(attemptsText(HangmanGame.MAX_ATTEMPTS));
        labelHints.setText("Escribe tu nombre y pulsa «Comenzar».");
        nameField.setDisable(false);
    }


    // Nueva partida
    private void startNewGame() {
        try {
            beginGameWithFittingWord(nameField.getText());
        } catch (IllegalArgumentException e) {
            gameStarted = false;
            labelHints.setText(e.getMessage());
            nameField.setDisable(false);
            nameField.requestFocus();
            return;
        } catch (IOException e) {

            gameStarted = false;
            showInitialState();
            labelHints.setText("No se pudo iniciar la partida. Intenta de nuevo.");
            showAlert(Alert.AlertType.ERROR, "Error al cargar palabras", e.getMessage());
            return;
        }

        gameStarted = true;
        nameField.setText(game.getPlayerName());
        nameField.setDisable(true);
        refreshBoard();
        labelHints.setText("¡Partida iniciada! Pulsa una letra en el teclado.");
        newGameButton.getParent().requestFocus();
    }

    // Las casillas son 7 entonc se descartan palabras más largas del archivo
    private void beginGameWithFittingWord(String name) throws IOException {
        for (int attempt = 0; attempt < MAX_WORD_RETRIES; attempt++) {
            game.startNewGame(name);
            if (game.getSecretWord().length() <= letterLabels.size()) {
                return;
            }
        }
        throw new IOException("No se encontró en palabras.txt una palabra de máximo "
                + letterLabels.size() + " letras.");
    }


    // Jugar con el teclado
    private void handleKeyTyped(KeyEvent event) {
        if (!gameStarted || game.getGameResult() != GameResult.IN_PROGRESS) {
            return; // sin partida activa no se procesan jugadas
        }
        if (event.isControlDown() || event.isAltDown() || event.isMetaDown()) {
            return; // atajos de teclado
        }

        String typed = event.getCharacter();
        if (typed == null || typed.isEmpty() || Character.isISOControl(typed.charAt(0))) {
            return; // Enter, Tab, Backspace, etc.
        }

        char key = typed.charAt(0);
        GuessStatus status = game.guessLetter(key);
        event.consume();

        refreshBoard();
        showGuessMessage(status, key);

        if (game.getGameResult() != GameResult.IN_PROGRESS) {
            finishGame();
        }
    }

    private void showGuessMessage(GuessStatus status, char key) {
        String letter = String.valueOf(Character.toUpperCase(key));
        if (status == GuessStatus.CORRECT) {
            int count = game.getLastMatchedCount();
            labelHints.setText("¡Bien! La letra «" + letter + "» aparece "
                    + count + (count == 1 ? " vez." : " veces."));
        } else if (status == GuessStatus.INCORRECT) {
            labelHints.setText("La letra «" + letter + "» no está en la palabra.");
        } else if (status == GuessStatus.ALREADY_GUESSED) {
            labelHints.setText("Ya probaste la letra «" + letter + "». Intenta con otra.");
        } else if (status == GuessStatus.INVALID_INPUT) {
            labelHints.setText("Entrada inválida: pulsa una letra del alfabeto.");
        }
        // GAME_OVER: no se procesan más jugadas
    }

    // ======================================================================
    // Cierre de la partida
    // ======================================================================
    private void finishGame() {
        if (game.getGameResult() == GameResult.WON) {
            labelHints.setText("¡Victoria! Descubriste la palabra.");
        } else {
            labelHints.setText("Derrota. La palabra secreta era: " + game.getSecretWord().toUpperCase());
        }

        nameField.setDisable(false); // permite cambiar el nombre para la siguiente partida

        // Si falló el guardado en historial.txt, se informa pero el resultado sigue visible
        String saveError = game.getHistorySaveError();
        if (saveError != null) {
            Platform.runLater(() ->
                    showAlert(Alert.AlertType.WARNING, "Historial no guardado", saveError));
        }
    }

    // ======================================================================
    // Actualización de la interfaz
    // ======================================================================
    private void refreshBoard() {
        labelIntentos.setText(attemptsText(game.getRemainingAttempts()));

        char[] revealed = game.getRevealedLetters();
        for (int i = 0; i < letterLabels.size(); i++) {
            Label box = letterLabels.get(i);
            if (i < revealed.length) {
                box.setVisible(true);
                box.setText(revealed[i] == '_' ? "" : String.valueOf(Character.toUpperCase(revealed[i])));
            } else {
                box.setText("");
                box.setVisible(false); // palabra más corta que 7 letras: se ocultan las casillas sobrantes
            }
        }
    }

    private void clearLetterBoxes() {
        for (Label box : letterLabels) {
            box.setText("");
            box.setVisible(true);
        }
    }

    private String attemptsText(int remaining) {
        return "Intentos restantes: " + remaining + " de " + HangmanGame.MAX_ATTEMPTS;
    }

    // ======================================================================
    // Navegación
    // ======================================================================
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