package academy.ui;

import academy.engine.GameSession;
import academy.models.WordEntry;

public class NonInteractiveUI implements UI {
    private final String testInput;

    public NonInteractiveUI(String testInput) {
        this.testInput = testInput.toLowerCase();
    }

    @Override
    public void startGame(GameSession gameSession) {
        // Симулируем ввод каждой буквы из тестового слова
        for (char c : testInput.toCharArray()) {
            if (gameSession.isFinished()) {
                break;
            }
            gameSession.guess(c);
        }

        // Выводим результат в формате: угаданные_буквы;POS/NEG
        String result = gameSession.getCurrentWordState() + ";" +
            (gameSession.isWon() ? "POS" : "NEG");
        System.out.println(result);
    }

    public static void runTest(String targetWord, String testInput) {
        WordEntry wordEntry = new WordEntry(targetWord, "-");

        int uniqueLetters = (int) targetWord.toLowerCase()
            .chars()
            .distinct()
            .count();

        GameSession gameSession = new GameSession(wordEntry, uniqueLetters);
        NonInteractiveUI ui = new NonInteractiveUI(testInput);
        ui.startGame(gameSession);
    }
}
