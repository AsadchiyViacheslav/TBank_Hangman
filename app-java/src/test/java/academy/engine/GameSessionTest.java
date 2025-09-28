package academy.engine;

import academy.models.GuessResult;
import academy.models.WordEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

public class GameSessionTest {

    private WordEntry testEntry;
    private GameSession session;

    @BeforeEach
    public void setUp() {
        testEntry = new WordEntry("тест", "Проверочное слово");
    }

    // ========== Тесты метода guess ==========

    @Test
    public void testCaseInsensitiveGuess() {
        session = new GameSession(new WordEntry("Привет", "-"), 5);

        // заглавная буква
        var res1 = session.guess('П');
        assertTrue(res1.isCorrect());
        assertFalse(session.isLost());
        assertFalse(session.isWon());
        assertTrue(session.getCurrentWordState().contains("п"));
        assertEquals("Правильно! Буква 'П' есть в слове.", res1.getMessage());
    }

    @Test
    public void testCorrectGuess() {
        session = new GameSession(testEntry, 5);

        GuessResult result = session.guess('т');

        assertTrue(result.isCorrect());
        assertEquals("т**т", result.getCurrentWordState());
        assertEquals("Правильно! Буква 'т' есть в слове.", result.getMessage());
        assertFalse(session.isFinished());
        assertFalse(session.isWon());
        assertEquals(0, session.getMistakes());
        assertEquals(5, session.getRemainingAttempts());
    }

    @Test
    public void testIncorrectGuess() {
        session = new GameSession(testEntry, 5);

        GuessResult result = session.guess('х');

        assertFalse(result.isCorrect());
        assertEquals("****", result.getCurrentWordState());
        assertEquals("Неправильно! Буквы 'х' нет в слове.", result.getMessage());
        assertFalse(session.isFinished());
        assertFalse(session.isWon());
        assertEquals(1, session.getMistakes());
        assertEquals(4, session.getRemainingAttempts());
    }

    @Test
    public void testDuplicateGuessCorrect() {
        session = new GameSession(testEntry, 5);

        session.guess('т');
        assertEquals(0, session.getMistakes());

        GuessResult result = session.guess('т');

        assertFalse(result.isCorrect());
        assertEquals("т**т", result.getCurrentWordState());
        assertEquals("Буква 'т' уже была введена!", result.getMessage());
        assertEquals(0, session.getMistakes()); // количество ошибок не изменилось
        assertEquals(5, session.getRemainingAttempts());
    }

    @Test
    public void testDuplicateGuessIncorrect() {
        session = new GameSession(testEntry, 5);

        session.guess('х');
        assertEquals(1, session.getMistakes());

        GuessResult result = session.guess('х');

        assertFalse(result.isCorrect());
        assertEquals("****", result.getCurrentWordState());
        assertEquals("Буква 'х' уже была введена!", result.getMessage());
        assertEquals(1, session.getMistakes()); // количество ошибок не изменилось
        assertEquals(4, session.getRemainingAttempts());
    }

    // ========== Тесты состояния игры ==========

    @Test
    public void testGameStateAfterEachInput() {
        session = new GameSession(new WordEntry("абв", "-"), 5);

        assertEquals("***", session.getCurrentWordState());

        session.guess('а');
        assertEquals("а**", session.getCurrentWordState());

        session.guess('б');
        assertEquals("аб*", session.getCurrentWordState());

        session.guess('г');
        assertEquals("аб*", session.getCurrentWordState());

        session.guess('в');
        assertEquals("абв", session.getCurrentWordState());
        assertTrue(session.isWon());
    }

    @Test
    public void testCurrentWordStateEmptyWord() {
        session = new GameSession(new WordEntry("", "Пустое слово"), 5);
        assertEquals("", session.getCurrentWordState());
        assertTrue(session.isWon()); // пустое слово считается угаданным
    }

    @Test
    public void testCurrentWordStateSingleCharacter() {
        session = new GameSession(new WordEntry("а", "Одна буква"), 5);
        assertEquals("*", session.getCurrentWordState());

        session.guess('а');
        assertEquals("а", session.getCurrentWordState());
        assertTrue(session.isWon());
    }

    // ========== Тесты победы ==========

    @Test
    public void testIsWonTrue() {
        session = new GameSession(new WordEntry("кот", "Животное"), 5);

        session.guess('к');
        session.guess('о');
        session.guess('т');

        assertTrue(session.isWon());
        assertTrue(session.isFinished());
        assertFalse(session.isLost());
    }

    @Test
    public void testIsWonFalse() {
        session = new GameSession(testEntry, 5);

        session.guess('т');
        session.guess('е');

        assertFalse(session.isWon());
        assertFalse(session.isFinished());
        assertFalse(session.isLost());
    }

    @Test
    public void testWinningGuessResult() {
        session = new GameSession(new WordEntry("а", "Буква"), 5);

        GuessResult result = session.guess('а');

        assertTrue(session.isWon());
        assertTrue(session.isFinished());
        assertEquals("а", result.getCurrentWordState());
    }

    // ========== Тесты поражения ==========

    @Test
    public void testIsLostAfterMaxAttempts() {
        session = new GameSession(new WordEntry("дом", "-"), 2);

        session.guess('х');
        assertFalse(session.isLost());
        session.guess('ц');
        assertTrue(session.isLost());
        assertTrue(session.isFinished());
        assertFalse(session.isWon());
        assertEquals(0, session.getRemainingAttempts());
    }


    @Test
    public void testLosingGuessResult() {
        session = new GameSession(new WordEntry("кот", "Животное"), 1);

        GuessResult result = session.guess('х');

        assertFalse(result.isCorrect());
        assertFalse(session.isWon());
        assertTrue(session.isFinished());
        assertEquals("***", result.getCurrentWordState());
    }

    // ========== Тесты getRemainingAttempts ==========

    @Test
    public void testGetRemainingAttemptsInitial() {
        session = new GameSession(testEntry, 6);
        assertEquals(6, session.getRemainingAttempts());
    }

    @Test
    public void testGetRemainingAttemptsAfterMistakes() {
        session = new GameSession(testEntry, 5);

        session.guess('х');
        assertEquals(4, session.getRemainingAttempts());

        session.guess('ц');
        assertEquals(3, session.getRemainingAttempts());

        session.guess('т');
        assertEquals(3, session.getRemainingAttempts());
    }

    @Test
    public void testGetRemainingAttemptsZero() {
        session = new GameSession(testEntry, 2);

        session.guess('х');
        session.guess('ц');

        assertEquals(0, session.getRemainingAttempts());
        assertTrue(session.isLost());
    }

    // ========== Тесты getHint ==========

    @Test
    public void testGetHint() {
        String expectedHint = "Тестовая подсказка";
        session = new GameSession(new WordEntry("слово", expectedHint), 5);

        assertEquals(expectedHint, session.getHint());
    }

}


