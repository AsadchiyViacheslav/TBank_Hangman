package academy.engine;

import academy.models.Category;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class CategorySelectorTest {

    @Test
    void testChoose_validInput_returnsCorrectCategory() {
        String simulatedInput = "1\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        CategorySelector selector = new CategorySelector(scanner);
        Category category = selector.choose();

        assertEquals(Category.values()[0], category);
    }

    @Test
    void testChoose_emptyInput_returnsNull() {
        String simulatedInput = "\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        CategorySelector selector = new CategorySelector(scanner);
        Category category = selector.choose();

        assertNull(category);
    }

    @Test
    void testChoose_invalidNumber_returnsNull() {
        String simulatedInput = "99\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        CategorySelector selector = new CategorySelector(scanner);
        Category category = selector.choose();

        assertNull(category);
    }

    @Test
    void testChoose_nonNumericInput_returnsNull() {
        String simulatedInput = "abc\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        CategorySelector selector = new CategorySelector(scanner);
        Category category = selector.choose();

        assertNull(category);
    }
}
