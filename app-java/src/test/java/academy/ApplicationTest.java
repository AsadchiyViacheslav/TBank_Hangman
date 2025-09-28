package academy;

import academy.models.Category;
import academy.models.Difficulty;
import academy.models.WordEntry;
import academy.engine.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class ApplicationTest {

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;

    @BeforeEach
    public void setUpStreams() {
        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(errContent));
    }

    @AfterEach
    public void restoreStreams() {
        System.setOut(originalOut);
        System.setErr(originalErr);
    }

    @Test
    public void testNonInteractiveMode_DifferentLengthWords_ShouldError() {
        String[] args = {"кот", "кото"};
        Application app = new Application();
        app.words = args;

        app.run();

        assertTrue(errContent.toString().contains("Ошибка"));
    }

    @Test
    public void testNonInteractiveMode_SameLengthWords_ShouldRun() {
        String[] args = {"кот", "кот"};
        Application app = new Application();
        app.words = args;

        assertDoesNotThrow(app::run);
    }

    @Test
    public void testInteractiveMode_NoCategoryOrDifficulty_ChoosesRandom() {
        Scanner scanner = new Scanner("\n\n"); // имитация Enter без ввода

        // мок WordsLoader
        WordsLoader loader = new WordsLoader() {
            @Override
            public Map<Category, Map<Difficulty, List<WordEntry>>> loadWords() {
                Map<Category, Map<Difficulty, List<WordEntry>>> data = new EnumMap<>(Category.class);
                Map<Difficulty, List<WordEntry>> diffMap = new EnumMap<>(Difficulty.class);
                diffMap.put(Difficulty.EASY, List.of(new WordEntry("кот", "-")));
                data.put(Category.ANIMALS, diffMap);
                return data;
            }
        };

        WordSelector selector = new WordSelector(loader.loadWords());

        Difficulty selectedDifficulty = selector.selectRandomDifficulty();
        Category selectedCategory = selector.selectRandomCategory();

        assertNotNull(selectedDifficulty);
        assertNotNull(selectedCategory);
    }

    @Test
    public void testInteractiveMode_NoAvailableWords_ShouldThrow() {
        Scanner scanner = new Scanner("\n\n");

        // мок WordsLoader - возвращает пустой словарь
        WordsLoader loader = new WordsLoader() {
            @Override
            public Map<Category, Map<Difficulty, List<WordEntry>>> loadWords() {
                return new EnumMap<>(Category.class);
            }
        };

        WordSelector selector = new WordSelector(loader.loadWords());

        assertThrows(IllegalStateException.class, () -> {
            selector.selectWord(Category.ANIMALS, Difficulty.EASY);
        });
    }
}
