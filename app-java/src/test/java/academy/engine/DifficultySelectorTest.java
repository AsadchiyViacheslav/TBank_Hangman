package academy.engine;

import academy.models.Difficulty;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class DifficultySelectorTest {

    @Test
    void testChoose_validInput_returnsCorrectDifficulty() {
        String simulatedInput = "1\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        DifficultySelector selector = new DifficultySelector(scanner);
        Difficulty difficulty = selector.choose();

        assertEquals(Difficulty.values()[0], difficulty);
    }

    @Test
    void testChoose_emptyInput_returnsNull() {
        String simulatedInput = "\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        DifficultySelector selector = new DifficultySelector(scanner);
        Difficulty difficulty = selector.choose();

        assertNull(difficulty);
    }

    @Test
    void testChoose_invalidNumber_returnsNull() {
        String simulatedInput = "99\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        DifficultySelector selector = new DifficultySelector(scanner);
        Difficulty difficulty = selector.choose();

        assertNull(difficulty);
    }

    @Test
    void testChoose_nonNumericInput_returnsNull() {
        String simulatedInput = "abc\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        DifficultySelector selector = new DifficultySelector(scanner);
        Difficulty difficulty = selector.choose();

        assertNull(difficulty);
    }
}
