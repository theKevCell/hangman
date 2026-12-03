package com.hangman;

import com.sun.tools.javac.Main;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;

public class MainClass extends Application {
    @Override
    public void start(Stage stage) throws IOException {

        loadFonts();
        FXMLLoader fxmlLoader = new FXMLLoader(MainClass.class.getResource("/com/hangman/view/menu-view.fxml"));

        Scene scene = new Scene(fxmlLoader.load(), 800, 600);

        stage.getIcons().add(new Image(MainClass.class.getResourceAsStream("/com/hangman/image/icono_hangman.png")));
        stage.setTitle("Hangman");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.sizeToScene();
        stage.show();

    }


    private void loadFonts() {

        // Fredoka Bold
        var fredoka = javafx.scene.text.Font.loadFont(
                getClass().getResourceAsStream(
                        "/com/hangman/font/Fredoka/static/Fredoka-Bold.ttf"
                ),
                20
        );

        // Nunito ExtraBold
        var nunito = javafx.scene.text.Font.loadFont(
                getClass().getResourceAsStream(
                        "/com/hangman/font/Nunito/static/Nunito-ExtraBold.ttf"
                ),
                20
        );

        if (fredoka == null) {
            System.err.println("Error: no se pudo cargar Fredoka Bold");
        } else {
            System.out.println("Fredoka: " + fredoka.getFamily());
        }

        if (nunito == null) {
            System.err.println("Error: no se pudo cargar Nunito ExtraBold");
        } else {
            System.out.println("Nunito: " + nunito.getFamily());
        }
    }

}