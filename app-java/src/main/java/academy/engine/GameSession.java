package academy.engine;

import academy.models.Difficulty;
import academy.models.WordEntry;
import java.util.HashSet;
import java.util.Set;

public class GameSession {
    private final WordEntry wordEntry;
    private final Difficulty difficulty;
    private final Set<Character> guessedLetters = new HashSet<>();
    private int mistakes = 0;

    public GameSession(WordEntry wordEntry, Difficulty difficulty) {
        this.wordEntry = wordEntry;
        this.difficulty = difficulty;
    }

    public boolean guess(char c) {
        c = Character.toLowerCase(c);
        if (wordEntry.getWord().indexOf(c) >= 0) {
            guessedLetters.add(c);
            return true;
        } else {
            mistakes++;
            return false;
        }
    }

    public String getMaskedWord() {
        StringBuilder sb = new StringBuilder();
        for (char ch : wordEntry.getWord().toCharArray()) {
            if (guessedLetters.contains(ch)) {
                sb.append(ch);
            } else {
                sb.append("*");
            }
        }
        return sb.toString();
    }

    public boolean isWon() {
        return !getMaskedWord().contains("*");
    }

    public boolean isLost() {
        return mistakes >= difficulty.getAttempts();
    }

    public int getMistakes() {
        return mistakes;
    }

    public int getRemainingAttempts() {
        return difficulty.getAttempts() - mistakes;
    }

    public WordEntry getWordEntry() {
        return wordEntry;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }
}
