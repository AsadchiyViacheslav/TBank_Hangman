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
    private final Map<Category, Map<Difficulty, List<WordEntry>>> wordsData;
    private final Random random = new Random();

    public WordEntry selectRandomWord() {
        Category randomCategory = selectRandomCategory();
        Difficulty randomDifficulty = selectRandomDifficulty();
        return selectWord(randomCategory, randomDifficulty);
    }

    public WordEntry selectWord(Category category, Difficulty difficulty) {
        List<WordEntry> words = wordsData.get(category).get(difficulty);
        if (words == null || words.isEmpty()) {
            throw new IllegalStateException("No words found for category: " + category + ", difficulty: " + difficulty);
        }
        return words.get(random.nextInt(words.size()));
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
