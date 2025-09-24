package academy.models;

public enum Difficulty {
    EASY(10),
    MEDIUM(8),
    HARD(6);

    private final int attempts;

    Difficulty(int attempts) {
        this.attempts = attempts;
    }

    public int getAttempts() {
        return attempts;
    }
}

