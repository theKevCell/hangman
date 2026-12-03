package com.hangman.persistence;
import com.hangman.model.HistoryEntry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class HistoryFileRepository {
    private final Path filePath;

    public HistoryFileRepository() {
        this("historial.txt");
    }

    public HistoryFileRepository(String fileName) {
        this.filePath = Paths.get(fileName);
    }

    // Guarda un objeto HistoryEntry al final de historial.txt conservando los anteriores
    public void save(HistoryEntry entry) throws IOException {
        String line = entry.toCsvLine() + System.lineSeparator();
        Files.writeString(
            filePath,
            line,
            StandardCharsets.UTF_8,
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        );
    }

    // Lee historial.txt y reconstruye la lista de objetos HistoryEntry
    public List<HistoryEntry> findAll() throws IOException {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        List<HistoryEntry> entries = new ArrayList<>();

        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                entries.add(HistoryEntry.fromCsvLine(line));
            }
        }
        return entries;
    }
}