package academy;

import academy.engine.CategorySelector;
import academy.engine.DifficultySelector;
import academy.engine.GameSession;
import academy.engine.WordSelector;
import academy.engine.WordsLoader;
import academy.models.Category;
import academy.models.Difficulty;
import academy.models.WordEntry;
import academy.ui.InteractiveUI;
import academy.ui.NonInteractiveUI;
import lombok.extern.slf4j.Slf4j;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.util.Map;
import java.util.List;
import java.util.Scanner;

@Slf4j
@Command(name = "Hangman game", version = "1.0", mixinStandardHelpOptions = true)
public class Application implements Runnable {

    @Parameters(
        arity = "0..2",
        paramLabel = "<word> <test_input>",
        description = "Два слова для тестового режима: загадываемое слово и пользовательский ввод"
    )
    private String[] words;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        if (isTestingMode()) {
            runNonInteractiveMode();
        } else {
            runInteractiveMode();
        }
    }

    private boolean isTestingMode() {
        return words != null && words.length == 2;
    }

    private void runNonInteractiveMode() {
        log.info("Запущен неинтерактивный режим");
        String targetWord = words[0];
        String testInput = words[1];

        if (targetWord.length() != testInput.length()) {
            System.err.println("Ошибка: целевое слово и ввод должны быть одинаковой длины!");
            log.error("Длина целевого слова != длине ввода пользователя ({} != {})", targetWord.length(), testInput.length());
            return;
        }

        NonInteractiveUI.runTest(targetWord, testInput);
    }

    private void runInteractiveMode() {
        log.info("Запущен интерактивный режим");
        System.out.println("=================ДОБРО ПОЖАЛОВАТЬ В ИГРУ 'ВИСЕЛИЦА'=================");

        try (Scanner scanner = new Scanner(System.in)) {
            GameSession gameSession = createInteractiveGameSession(scanner);
            InteractiveUI ui = new InteractiveUI();
            ui.startGame(gameSession);
        } catch (Exception e) {
            log.error("Ошибка запуска интерактивного режима", e);
            System.err.println("Произошла ошибка при запуске игры в интерактивном режиме: " + e.getMessage());
        }
    }

    private GameSession createInteractiveGameSession(Scanner scanner) {
        WordsLoader wordsLoader = new WordsLoader();
        Map<Category, Map<Difficulty, List<WordEntry>>> wordsData = wordsLoader.loadWords();
        WordSelector wordSelector = new WordSelector(wordsData);

        DifficultySelector difficultySelector = new DifficultySelector(scanner);
        CategorySelector categorySelector = new CategorySelector(scanner);

        Difficulty selectedDifficulty = difficultySelector.choose();
        if (selectedDifficulty == null) {
            selectedDifficulty = wordSelector.selectRandomDifficulty();
        }

        Category selectedCategory = categorySelector.choose();
        if (selectedCategory == null) {
            selectedCategory = wordSelector.selectRandomCategory();
        }

        System.out.println("Выбранные сложность и категория: " + selectedDifficulty + " " + selectedCategory);

        WordEntry selectedWord = wordSelector.selectWord(selectedCategory, selectedDifficulty);
        int maxAttempts = selectedDifficulty.getAttempts();

        return new GameSession(selectedWord, maxAttempts);
    }
}
