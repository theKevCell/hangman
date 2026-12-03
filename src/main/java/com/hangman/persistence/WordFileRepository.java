package com.hangman.persistence;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WordFileRepository {
    private final Path filePath;
    private final Random random;

    public WordFileRepository() {
        this("palabras.txt");
    }

    public WordFileRepository(String fileName) {
        this.filePath = Paths.get(fileName);
        this.random = new Random();
    }

    public String getRandomWord() throws IOException {
        if (!Files.exists(filePath) || !Files.isReadable(filePath)) {
            throw new IOException("No se encontró o no se puede leer el archivo: " + filePath);
        }

        List<String> rawLines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        List<String> validWords = new ArrayList<>();

        for (String line : rawLines) {
            String cleaned = line.trim();
            if (!cleaned.isEmpty()) {
                validWords.add(cleaned);
            }
        }

        if (validWords.isEmpty()) {
            throw new IOException("El archivo de palabras está vacío o no contiene palabras válidas.");
        }

        int index = random.nextInt(validWords.size());
        return validWords.get(index);
    }
}