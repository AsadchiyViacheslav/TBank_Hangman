package academy.engine;

import academy.models.Category;
import academy.models.Difficulty;
import academy.models.WordEntry;
import java.util.*;

public class Game {
    private final Map<Category, Map<Difficulty, List<WordEntry>>> dictionary;
    private final Random random = new Random();

    public Game(Map<Category, Map<Difficulty, List<WordEntry>>> dictionary) {
        this.dictionary = dictionary;
    }

    public GameSession start(Category category, Difficulty difficulty) {
        List<WordEntry> words = dictionary
            .getOrDefault(category, Collections.emptyMap())
            .getOrDefault(difficulty, Collections.emptyList());

        if (words.isEmpty()) {
            throw new RuntimeException("Нет слов для " + category + " / " + difficulty);
        }

        WordEntry chosen = words.get(random.nextInt(words.size()));
        return new GameSession(chosen, difficulty);
    }
}
