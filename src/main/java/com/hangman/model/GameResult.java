package com.hangman.model;
public enum GameResult {
    IN_PROGRESS("En curso"),
    WON("Victoria"),
    LOST("Derrota");

    private final String label;

    GameResult(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}