package academy.ui;

import academy.engine.GameSession;
import academy.models.WordEntry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class InteractiveUITest {

    private final PrintStream originalOut = System.out;
    private final InputStream originalIn = System.in;
    private ByteArrayOutputStream outputStream;

    @BeforeEach
    public void setUp() {
        outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    public void cleanup() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }

    // ========== Тесты обработки некорректного ввода ==========

    @Test
    public void testMultiCharInputIsIgnoredAndPromptsAgain() throws UnsupportedEncodingException {
        String simulatedInput = "аб\nа\nб\n"; // первая строка - опечатка (должна быть отклонена)
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        WordEntry entry = new WordEntry("аб", "-");
        GameSession session = new GameSession(entry, 5);

        InteractiveUI ui = new InteractiveUI();
        ui.startGame(session);

        String output = outputStream.toString(StandardCharsets.UTF_8);

        assertTrue(session.isWon());
        assertTrue(output.contains("Пожалуйста, введите только одну букву"));
    }
    

    @Test
    public void testNonCyrillicInputIsRejected() throws UnsupportedEncodingException {
        String simulatedInput = "b\n5\n!\nб\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        WordEntry entry = new WordEntry("б", "Буква");
        GameSession session = new GameSession(entry, 5);

        InteractiveUI ui = new InteractiveUI();
        ui.startGame(session);

        String output = outputStream.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("можно вводить только русские буквы"));
        assertTrue(session.isWon());
    }


    // ========== Тесты функции подсказки ==========

    @Test
    public void testHintFunctionality() throws UnsupportedEncodingException {
        String simulatedInput = "hint\nк\nо\nт\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        WordEntry entry = new WordEntry("кот", "Домашнее животное");
        GameSession session = new GameSession(entry, 5);

        InteractiveUI ui = new InteractiveUI();
        ui.startGame(session);

        String output = outputStream.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Подсказка: Домашнее животное"));
        assertTrue(session.isWon());
    }

    @Test
    public void testHintCaseInsensitive() throws UnsupportedEncodingException {
        String simulatedInput = "HINT\nHint\nhInT\nа\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        WordEntry entry = new WordEntry("а", "Буква");
        GameSession session = new GameSession(entry, 5);

        InteractiveUI ui = new InteractiveUI();
        ui.startGame(session);

        String output = outputStream.toString(StandardCharsets.UTF_8);

        int hintCount = output.split("Подсказка:").length - 1;
        assertEquals(3, hintCount);
        assertTrue(session.isWon());
    }

    // ========== Тесты завершения игры ==========

    @Test
    public void testGameEndWin() throws UnsupportedEncodingException {
        String simulatedInput = "к\nо\nт\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        WordEntry entry = new WordEntry("кот", "Животное");
        GameSession session = new GameSession(entry, 5);

        InteractiveUI ui = new InteractiveUI();
        ui.startGame(session);

        String output = outputStream.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("ПОЗДРАВЛЯЕМ! ВЫ ВЫИГРАЛИ!"));
        assertTrue(output.contains("Вы угадали слово: кот"));
    }

    @Test
    public void testGameEndLoss() throws UnsupportedEncodingException {
        String simulatedInput = "х\nц\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        WordEntry entry = new WordEntry("кот", "Животное");
        GameSession session = new GameSession(entry, 2);

        InteractiveUI ui = new InteractiveUI();
        ui.startGame(session);

        String output = outputStream.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("ИГРА ОКОНЧЕНА! ВЫ ПРОИГРАЛИ!"));
        assertTrue(output.contains("Правильное слово было: кот"));
        assertTrue(output.contains("Подсказка была: Животное"));
    }

    // ========== Тесты отображения интерфейса ==========

    @Test
    public void testWelcomeMessageDisplay() throws UnsupportedEncodingException {
        String simulatedInput = "к\nо\nт\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        WordEntry entry = new WordEntry("кот", "Животное");
        GameSession session = new GameSession(entry, 5);

        InteractiveUI ui = new InteractiveUI();
        ui.startGame(session);

        String output = outputStream.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("ПРАВИЛА"));
        assertTrue(output.contains("Количество попыток: 5"));
        assertTrue(output.contains("введите 'hint'"));
        assertTrue(output.contains("только русские буквы"));
    }

    @Test
    public void testGameStateDisplay() throws UnsupportedEncodingException {
        String simulatedInput = "к\nо\nт\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        WordEntry entry = new WordEntry("кот", "Животное");
        GameSession session = new GameSession(entry, 5);

        InteractiveUI ui = new InteractiveUI();
        ui.startGame(session);

        String output = outputStream.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Слово:"));
        assertTrue(output.contains("Оставшиеся попытки:"));
        assertTrue(output.contains("Использованные буквы:"));
        assertTrue(output.contains("Введите букву"));
    }

    @Test
    public void testProgressiveWordDisplay() throws UnsupportedEncodingException {
        String simulatedInput = "к\nо\nт\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        WordEntry entry = new WordEntry("кот", "Животное");
        GameSession session = new GameSession(entry, 5);

        InteractiveUI ui = new InteractiveUI();
        ui.startGame(session);

        String output = outputStream.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("***"));
        assertTrue(output.contains("к**"));
        assertTrue(output.contains("ко*"));
        assertTrue(output.contains("кот"));
    }

    // ========== Тесты обработки регистра ==========

    @Test
    public void testUppercaseInputNormalization() throws UnsupportedEncodingException {
        String simulatedInput = "К\nО\nТ\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        WordEntry entry = new WordEntry("кот", "Животное");
        GameSession session = new GameSession(entry, 5);

        InteractiveUI ui = new InteractiveUI();
        ui.startGame(session);

        assertTrue(session.isWon());

        String output = outputStream.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("ПОЗДРАВЛЯЕМ"));
    }

    @Test
    public void testMixedCaseInput() {
        String simulatedInput = "К\nо\nТ\n";
        System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));

        WordEntry entry = new WordEntry("кот", "Животное");
        GameSession session = new GameSession(entry, 5);

        InteractiveUI ui = new InteractiveUI();
        ui.startGame(session);

        assertTrue(session.isWon());
    }


}
