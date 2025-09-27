package academy;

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
        log.info("Non-interactive testing mode started");
        String targetWord = words[0];
        String testInput = words[1];

        // Проверка на одинаковую длину (требование)
        if (targetWord.length() != testInput.length()) {
            System.err.println("Ошибка: целевое слово и тестовый ввод должны быть одинаковой длины.");
            log.error("Target word length != test input length ({} != {})", targetWord.length(), testInput.length());
            return;
        }

        NonInteractiveUI.runTest(targetWord, testInput);
    }

    private void runInteractiveMode() {
        log.info("Interactive mode enabled");

        try (Scanner scanner = new Scanner(System.in)) {
            WordsLoader wordsLoader = new WordsLoader();
            Map<Category, Map<Difficulty, List<WordEntry>>> wordsData = wordsLoader.loadWords();
            WordSelector wordSelector = new WordSelector(wordsData);

            // выбор сложности
            System.out.println("Выберите сложность (нажмите Enter для случайной):");
            Difficulty[] difficulties = Difficulty.values();
            for (int i = 0; i < difficulties.length; i++) {
                System.out.printf(" %d - %s%n", i + 1, difficulties[i].name());
            }
            System.out.print("Ваш выбор: ");
            String diffInput = scanner.nextLine().trim();

            Difficulty selectedDifficulty;
            if (diffInput.isEmpty()) {
                selectedDifficulty = wordSelector.selectRandomDifficulty();
                System.out.println("Выбрана случайная сложность: " + selectedDifficulty);
            } else {
                try {
                    int choice = Integer.parseInt(diffInput);
                    if (choice >= 1 && choice <= difficulties.length) {
                        selectedDifficulty = difficulties[choice - 1];
                    } else {
                        selectedDifficulty = wordSelector.selectRandomDifficulty();
                        System.out.println("Некорректная цифра — выбрана случайная сложность: " + selectedDifficulty);
                    }
                } catch (NumberFormatException e) {
                    selectedDifficulty = wordSelector.selectRandomDifficulty();
                    System.out.println("Некорректный ввод — выбрана случайная сложность: " + selectedDifficulty);
                }
            }

            // выбор категории
            System.out.println("\nВыберите категорию (нажмите Enter для случайной):");
            Category[] categories = Category.values();
            for (int i = 0; i < categories.length; i++) {
                System.out.printf(" %d - %s%n", i + 1, categories[i].name());
            }
            System.out.print("Ваш выбор: ");
            String catInput = scanner.nextLine().trim();

            Category selectedCategory;
            if (catInput.isEmpty()) {
                selectedCategory = wordSelector.selectRandomCategory();
                System.out.println("Выбрана случайная категория: " + selectedCategory);
            } else {
                try {
                    int choice = Integer.parseInt(catInput);
                    if (choice >= 1 && choice <= categories.length) {
                        selectedCategory = categories[choice - 1];
                    } else {
                        selectedCategory = wordSelector.selectRandomCategory();
                        System.out.println("Некорректная цифра — выбрана случайная категория: " + selectedCategory);
                    }
                } catch (NumberFormatException e) {
                    selectedCategory = wordSelector.selectRandomCategory();
                    System.out.println("Некорректный ввод — выбрана случайная категория: " + selectedCategory);
                }
            }

            // Проверка на наличие слов
            if (!wordSelector.hasWords(selectedCategory, selectedDifficulty)) {
                System.out.println("\nВ выбранной категории/сложности нет слов. Выбираем случайную пару...");
                int tries = 0;
                do {
                    selectedCategory = wordSelector.selectRandomCategory();
                    selectedDifficulty = wordSelector.selectRandomDifficulty();
                    tries++;
                } while (!wordSelector.hasWords(selectedCategory, selectedDifficulty) && tries < 10);

                if (!wordSelector.hasWords(selectedCategory, selectedDifficulty)) {
                    throw new IllegalStateException("Не удалось найти слова для игры.");
                }

                System.out.println("Выбрано: категория=" + selectedCategory + ", сложность=" + selectedDifficulty);
            }

            WordEntry selectedWord = wordSelector.selectWord(selectedCategory, selectedDifficulty);
            int maxAttempts = selectedDifficulty.getAttempts();

            GameSession gameSession = new GameSession(selectedWord, maxAttempts);
            InteractiveUI ui = new InteractiveUI();

            log.info("Selected word: {}, difficulty: {}, attempts: {}",
                selectedWord.getWord(), selectedDifficulty, maxAttempts);

            ui.startGame(gameSession);
        } catch (Exception e) {
            log.error("Error during interactive game", e);
            System.err.println("Произошла ошибка при запуске игры: " + e.getMessage());
        }
    }

}
