package academy.engine;

import academy.models.Category;
import academy.models.Difficulty;
import academy.models.WordEntry;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class WordSelectorTest {

    // свой словарь слов
    private Map<Category, Map<Difficulty, List<WordEntry>>> makeSampleData() {
        Map<Category, Map<Difficulty, List<WordEntry>>> data = new EnumMap<>(Category.class);

        Map<Difficulty, List<WordEntry>> animals = new EnumMap<>(Difficulty.class);
        animals.put(Difficulty.EASY, Arrays.asList(new WordEntry("кот", "ток наоборот"), new WordEntry("лев", "король зверей")));
        animals.put(Difficulty.MEDIUM, Collections.emptyList());
        data.put(Category.ANIMALS, animals);

        Map<Difficulty, List<WordEntry>> fruits = new EnumMap<>(Difficulty.class);
        fruits.put(Difficulty.EASY, Arrays.asList(new WordEntry("яблоко", "-")));
        data.put(Category.FRUITS, fruits);

        // остальные категории пустые
        for (Category c : Category.values()) {
            data.putIfAbsent(c, new EnumMap<>(Difficulty.class));
        }

        return data;
    }

    @Test
    public void testSelectWordForAvailablePair() {
        var data = makeSampleData();
        WordSelector selector = new WordSelector(data);

        WordEntry w = selector.selectWord(Category.ANIMALS, Difficulty.EASY);
        assertNotNull(w);
        assertTrue(w.getWord().equals("кот") || w.getWord().equals("лев"));
    }

    @Test
    public void testSelectWordFallsBackWhenPairEmpty() {
        var data = makeSampleData();
        WordSelector selector = new WordSelector(data);

        WordEntry fallback = selector.selectWord(Category.ANIMALS, Difficulty.MEDIUM);
        assertNotNull(fallback);
        assertNotEquals("", fallback.getWord());
    }

    @Test
    public void testHasWords() {
        var data = makeSampleData();
        WordSelector selector = new WordSelector(data);

        assertTrue(selector.hasWords(Category.ANIMALS, Difficulty.EASY));
        assertFalse(selector.hasWords(Category.ANIMALS, Difficulty.MEDIUM));
        assertFalse(selector.hasWords(Category.FRUITS, Difficulty.MEDIUM));
    }

    @Test
    public void testSelectWordThrowsIfNoWordsFound() {
        Map<Category, Map<Difficulty, List<WordEntry>>> emptyData = new EnumMap<>(Category.class);
        for (Category c : Category.values()) {
            emptyData.put(c, new EnumMap<>(Difficulty.class));
        }

        WordSelector selector = new WordSelector(emptyData);

        assertThrows(IllegalStateException.class, () -> {
            selector.selectWord(Category.ANIMALS, Difficulty.EASY);
        });
    }

    @Test
    public void testSelectRandomCategory() {
        var data = makeSampleData();
        WordSelector selector = new WordSelector(data);

        Category randomCat = selector.selectRandomCategory();
        assertNotNull(randomCat);
        assertTrue(Arrays.asList(Category.values()).contains(randomCat));
    }

    @Test
    public void testSelectRandomDifficulty() {
        var data = makeSampleData();
        WordSelector selector = new WordSelector(data);

        Difficulty randomDiff = selector.selectRandomDifficulty();
        assertNotNull(randomDiff);
        assertTrue(Arrays.asList(Difficulty.values()).contains(randomDiff));
    }

    @Test
    public void testFallbackAlwaysFindsWordWhenExists() {
        var data = makeSampleData();
        WordSelector selector = new WordSelector(data);

        boolean found = false;
        for (int i = 0; i < 50; i++) {
            WordEntry word = selector.selectWord(Category.ANIMALS, Difficulty.MEDIUM);
            if (word != null && !word.getWord().isEmpty()) {
                found = true;
                break;
            }
        }
        assertTrue(found, "Fallback должен находить слово хотя бы раз за несколько попыток");
    }
}
