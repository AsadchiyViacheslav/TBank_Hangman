package academy.models;

import lombok.Getter;

@Getter
public enum Difficulty {
    EASY(8),
    MEDIUM(6),
    HARD(4);

    private final int attempts;

    Difficulty(int attempts) {
        this.attempts = attempts;
    }

}

