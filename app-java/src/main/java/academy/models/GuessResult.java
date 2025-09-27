package academy.models;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GuessResult {
    private final boolean isCorrect;
    private final String currentWordState;
    private final String message;
    private final boolean gameFinished;
    private final boolean gameWon;
}
