package academy.engine;

import academy.models.Category;
import academy.models.Difficulty;
import academy.models.WordEntry;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.Random;

@RequiredArgsConstructor
public class WordSelector {
    private static final int MAX_RANDOM_TRIES = 10; // 10 попыток на выбор слова случайно

    private final Map<Category, Map<Difficulty, List<WordEntry>>> wordsData;
    private final Random random = new Random();

    public WordEntry selectWord(Category category, Difficulty difficulty) {
        if (hasWords(category, difficulty)) {
            List<WordEntry> words = wordsData.get(category).get(difficulty);
            return words.get(random.nextInt(words.size()));
        }

        //выбор слова случайно
        int tries = 0;
        while (tries < MAX_RANDOM_TRIES) {
            Category randomCategory = selectRandomCategory();
            Difficulty randomDifficulty = selectRandomDifficulty();
            if (hasWords(randomCategory, randomDifficulty)) {
                List<WordEntry> words = wordsData.get(randomCategory).get(randomDifficulty);
                return words.get(random.nextInt(words.size()));
            }
            tries++;
        }

        throw new IllegalStateException("Не удалось найти слова для игры.");
    }

    public Category selectRandomCategory() {
        Category[] categories = Category.values();
        return categories[random.nextInt(categories.length)];
    }

    public Difficulty selectRandomDifficulty() {
        Difficulty[] difficulties = Difficulty.values();
        return difficulties[random.nextInt(difficulties.length)];
    }

    public boolean hasWords(Category category, Difficulty difficulty) {
        return wordsData.containsKey(category) &&
            wordsData.get(category).containsKey(difficulty) &&
            !wordsData.get(category).get(difficulty).isEmpty();
    }
}
