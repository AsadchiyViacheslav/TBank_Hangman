package academy.ui;

import academy.engine.GameSession;
import academy.models.WordEntry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

public class NonInteractiveUITest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outputStream;

    @BeforeEach
    public void setUp() {
        outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    public void tearDown() {
        System.setOut(originalOut);
    }

    // ========== Тесты успешного завершения игры ==========

    @Test
    public void testRunTestReturnsPOSForCorrectSequence() throws UnsupportedEncodingException {
        NonInteractiveUI.runTest("абв", "абв");

        String out = outputStream.toString(StandardCharsets.UTF_8).trim();
        assertTrue(out.endsWith(";POS"));
        assertTrue(out.startsWith("абв"));
    }

    @Test
    public void testRunTestPOSWithDifferentOrder() throws UnsupportedEncodingException {
        NonInteractiveUI.runTest("кот", "отк");

        String out = outputStream.toString(StandardCharsets.UTF_8).trim();
        assertTrue(out.endsWith(";POS"));
        assertTrue(out.startsWith("кот"));
    }

    @Test
    public void testRunTestPOSSingleCharacter() throws UnsupportedEncodingException {
        NonInteractiveUI.runTest("я", "я");

        String out = outputStream.toString(StandardCharsets.UTF_8).trim();
        assertEquals("я;POS", out);
    }

    // ========== Тесты проигрышных сценариев ==========

    @Test
    public void testRunTestReturnsNEGForIncorrectSequence() throws UnsupportedEncodingException {
        NonInteractiveUI.runTest("кот", "абв");

        String out = outputStream.toString(StandardCharsets.UTF_8).trim();
        assertTrue(out.endsWith(";NEG"));
        assertEquals("***;NEG", out);
    }

    @Test
    public void testRunTestNEGPartialGuess() throws UnsupportedEncodingException {
        NonInteractiveUI.runTest("солнце", "соаааа");

        String out = outputStream.toString(StandardCharsets.UTF_8).trim();
        assertTrue(out.endsWith(";NEG"));
        assertTrue(out.startsWith("со****"));
    }

    @Test
    public void testRunTestNEGEmptyInput() throws UnsupportedEncodingException {
        NonInteractiveUI.runTest("слово", "");

        String out = outputStream.toString(StandardCharsets.UTF_8).trim();
        assertTrue(out.endsWith(";NEG"));
        assertEquals("*****;NEG", out);
    }

    // ========== Тесты регистронезависимости ==========

    @Test
    public void testRunTestCaseInsensitive() throws UnsupportedEncodingException {
        // ввод в разном регистре
        NonInteractiveUI.runTest("Кот", "КОТ");

        String out = outputStream.toString(StandardCharsets.UTF_8).trim();
        assertTrue(out.endsWith(";POS"));
        assertTrue(out.toLowerCase().startsWith("кот"));
    }
}
