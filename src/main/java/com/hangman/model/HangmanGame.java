package com.hangman.model;
import com.hangman.persistence.HistoryFileRepository;
import com.hangman.persistence.WordFileRepository;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HangmanGame {
    public static final int MAX_ATTEMPTS = 6;

    private final WordFileRepository wordRepository;
    private final HistoryFileRepository historyRepository;

    private String playerName;
    private String secretWord;
    private char[] revealedLetters;
    private Set<Character> guessedLetters;
    private int remainingAttempts;
    private GameResult gameResult;
    private char lastGuessedLetter;
    private int lastMatchedCount;
    private boolean historySaved;
    private String historySaveError;

    public HangmanGame() {
        this(new WordFileRepository(), new HistoryFileRepository());
    }

    public HangmanGame(WordFileRepository wordRepository, HistoryFileRepository historyRepository) {
        this.wordRepository = wordRepository;
        this.historyRepository = historyRepository;
        this.guessedLetters = new HashSet<>();
        this.gameResult = GameResult.IN_PROGRESS;
    }

    // Valida el nombre del jugador, carga una palabra aleatoria y reinicia el estado
    public void startNewGame(String playerName) throws IOException {
        if (playerName == null || playerName.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del jugador no puede estar vacío.");
        }
        if (playerName.contains(",")) {
            throw new IllegalArgumentException("El nombre del jugador no puede contener comas.");
        }

        String selectedWord = wordRepository.getRandomWord();

        this.playerName = playerName.trim();
        this.secretWord = selectedWord;
        this.revealedLetters = new char[secretWord.length()];
        Arrays.fill(this.revealedLetters, '_');
        this.guessedLetters.clear();
        this.remainingAttempts = MAX_ATTEMPTS;
        this.gameResult = GameResult.IN_PROGRESS;
        this.lastGuessedLetter = '\0';
        this.lastMatchedCount = 0;
        this.historySaved = false;
        this.historySaveError = null;
    }

    // Procesa cada tecla presionada durante la partida
    public GuessStatus guessLetter(char input) {
        if (gameResult != GameResult.IN_PROGRESS) {
            return GuessStatus.GAME_OVER;
        }

        if (!Character.isLetter(input)) {
            return GuessStatus.INVALID_INPUT;
        }

        char normalized = Character.toLowerCase(input);

        if (guessedLetters.contains(normalized)) {
            return GuessStatus.ALREADY_GUESSED;
        }

        guessedLetters.add(normalized);
        this.lastGuessedLetter = normalized;

        int matches = 0;
        for (int i = 0; i < secretWord.length(); i++) {
            if (secretWord.charAt(i) == normalized) {
                revealedLetters[i] = normalized;
                matches++;
            }
        }

        this.lastMatchedCount = matches;

        if (matches > 0) {
            if (isWordFullyRevealed()) {
                gameResult = GameResult.WON;
                saveGameToHistoryOnce();
            }
            return GuessStatus.CORRECT;
        } else {
            remainingAttempts--;
            if (remainingAttempts <= 0) {
                remainingAttempts = 0;
                gameResult = GameResult.LOST;
                revealFullWord();
                saveGameToHistoryOnce();
            }
            return GuessStatus.INCORRECT;
        }
    }

    private boolean isWordFullyRevealed() {
        for (char c : revealedLetters) {
            if (c == '_') {
                return false;
            }
        }
        return true;
    }

    private void revealFullWord() {
        for (int i = 0; i < secretWord.length(); i++) {
            revealedLetters[i] = secretWord.charAt(i);
        }
    }

    // Garantiza que el resultado se agregue una sola vez a historial.txt
    private void saveGameToHistoryOnce() {
        if (historySaved) {
            return;
        }
        try {
            HistoryEntry entry = new HistoryEntry(
                playerName,
                secretWord,
                gameResult,
                getErrors()
            );
            historyRepository.save(entry);
            historySaved = true;
            historySaveError = null;
        } catch (IOException e) {
            historySaveError = "No se pudo guardar la partida en el historial: " + e.getMessage();
        }
    }

    public List<HistoryEntry> getHistory() throws IOException {
        return historyRepository.findAll();
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getSecretWord() {
        return secretWord;
    }

    public char[] getRevealedLetters() {
        return revealedLetters == null ? new char[0] : Arrays.copyOf(revealedLetters, revealedLetters.length);
    }

    public int getRemainingAttempts() {
        return remainingAttempts;
    }

    public int getErrors() {
        return MAX_ATTEMPTS - remainingAttempts;
    }

    public GameResult getGameResult() {
        return gameResult;
    }

    public char getLastGuessedLetter() {
        return lastGuessedLetter;
    }

    public int getLastMatchedCount() {
        return lastMatchedCount;
    }

    public String getHistorySaveError() {
        return historySaveError;
    }
}