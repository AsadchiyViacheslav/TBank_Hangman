package academy.engine;

import academy.models.GuessResult;
import academy.models.WordEntry;
import lombok.Getter;

import java.util.HashSet;
import java.util.Set;

@Getter
public class GameSession {
    private static final char PLACEHOLDER = '*';

    private final WordEntry answer;
    private final Set<Character> guessedLetters;
    private final int maxAttempts;
    private int mistakes;

    public GameSession(WordEntry answer, int maxAttempts) {
        this.answer = answer;
        this.maxAttempts = maxAttempts;
        this.guessedLetters = new HashSet<>();
        this.mistakes = 0;
    }

    public GuessResult guess(char letter) {
        char lowerLetter = Character.toLowerCase(letter);

        if (guessedLetters.contains(lowerLetter)) {
            return new GuessResult(false, getCurrentWordState(),
                "Буква '" + letter + "' уже была введена!", isFinished(), isWon());
        }

        guessedLetters.add(lowerLetter);
        boolean isCorrect = answer.getWord().contains(String.valueOf(lowerLetter));

        if (!isCorrect) {
            mistakes++;
        }

        String message = isCorrect ?
            "Правильно! Буква '" + letter + "' есть в слове." :
            "Неправильно! Буквы '" + letter + "' нет в слове.";

        return new GuessResult(isCorrect, getCurrentWordState(), message, isFinished(), isWon());
    }

    public String getCurrentWordState() {
        StringBuilder result = new StringBuilder();
        for (char c : answer.getWord().toCharArray()) {
            if (guessedLetters.contains(c)) {
                result.append(c);
            } else {
                result.append(PLACEHOLDER);
            }
        }
        return result.toString();
    }

    public boolean isFinished() {
        return isWon() || isLost();
    }

    public boolean isWon() {
        return answer.getWord().chars()
            .allMatch(c -> guessedLetters.contains((char) c));
    }

    public boolean isLost() {
        return mistakes >= maxAttempts;
    }

    public String getHangmanState() {
        return HangmanState.getHangmanArt(mistakes, maxAttempts);
    }

    public int getRemainingAttempts() {
        return Math.max(0, maxAttempts - mistakes);
    }

    public String getHint() {
        return answer.getHint();
    }
}
