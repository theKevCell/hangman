package com.hangman.model;

public class HistoryEntry {
    private final String playerName;
    private final String secretWord;
    private final String result;
    private final int errors;

    public HistoryEntry(String playerName, String secretWord, GameResult result, int errors) {
        this(playerName, secretWord, result.getLabel(), errors);
    }

    public HistoryEntry(String playerName, String secretWord, String result, int errors) {
        this.playerName = playerName;
        this.secretWord = secretWord;
        this.result = result;
        this.errors = errors;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getSecretWord() {
        return secretWord;
    }

    public String getResult() {
        return result;
    }

    public int getErrors() {
        return errors;
    }

    public String toCsvLine() {
        return playerName + ", " + secretWord + ", " + result + ", " + errors;
    }

    public static HistoryEntry fromCsvLine(String line) {
        String[] parts = line.split(",");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Línea de historial inválida: " + line);
        }
        return new HistoryEntry(
            parts[0].trim(),
            parts[1].trim(),
            parts[2].trim(),
            Integer.parseInt(parts[3].trim())
        );
    }
}