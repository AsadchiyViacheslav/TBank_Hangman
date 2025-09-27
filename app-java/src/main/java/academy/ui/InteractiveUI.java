package academy.ui;

import academy.engine.GameSession;
import academy.models.GuessResult;
import lombok.extern.slf4j.Slf4j;

import java.util.Scanner;

@Slf4j
public class InteractiveUI implements UI {
    private final Scanner scanner = new Scanner(System.in);


    @Override
    public void startGame(GameSession gameSession) {
        displayWelcome(gameSession);

        while (!gameSession.isFinished()) {
            displayGameState(gameSession);
            String input = getUserInput();

            // Пользователь запросил подсказку
            if ("hint".equalsIgnoreCase(input)) {
                System.out.println("Подсказка: " + gameSession.getHint());
                continue;
            }
            char guess = input.charAt(0);
            GuessResult result = gameSession.guess(guess);
            displayResult(result);
        }

        displayGameEnd(gameSession);
    }

    private void displayWelcome(GameSession gameSession) {
        System.out.println("=== ДОБРО ПОЖАЛОВАТЬ В ИГРУ 'ВИСЕЛИЦА' ===");
        System.out.println("Угадайте слово, вводя буквы по одной!");
        System.out.println("Количество попыток: " + gameSession.getMaxAttempts());
        System.out.println("Если хотите получить подсказку введите 'hint' в любой момент.");
        System.out.println("ВНИМАНИЕ: вводить можно только русские буквы (или 'hint').");
        System.out.println("=========================================");
    }

    private void displayGameState(GameSession gameSession) {
        System.out.println("\n" + gameSession.getHangmanState());
        System.out.println("Слово: " + gameSession.getCurrentWordState());
        System.out.println("Оставшиеся попытки: " + gameSession.getRemainingAttempts());
        System.out.println("Использованные буквы: " + gameSession.getGuessedLetters());
    }

    private String getUserInput() {
        System.out.print("\nВведите букву (или 'hint'): ");
        String input = scanner.nextLine().trim();

        while (true) {
            if (input.equalsIgnoreCase("hint")) {
                return "hint";
            }
            if (input.length() != 1) {
                System.out.println("Пожалуйста, введите только одну букву или 'hint'!");
            } else {
                char ch = input.charAt(0);
                char lower = Character.toLowerCase(ch);
                // Проверка: русская буква (а-я, ё)
                if ((lower >= 'а' && lower <= 'я') || lower == 'ё') {
                    return String.valueOf(lower);
                } else {
                    System.out.println("Ошибка: можно вводить только русские буквы (а-я, ё).");
                }
            }
            System.out.print("Введите букву (или 'hint'): ");
            input = scanner.nextLine().trim();
        }
    }

    private void displayResult(GuessResult result) {
        System.out.println(result.getMessage());
    }

    private void displayGameEnd(GameSession gameSession) {
        System.out.println("\n" + gameSession.getHangmanState());
        System.out.println("Слово: " + gameSession.getCurrentWordState());

        if (gameSession.isWon()) {
            System.out.println("🎉 ПОЗДРАВЛЯЕМ! ВЫ ВЫИГРАЛИ! 🎉");
            System.out.println("Вы угадали слово: " + gameSession.getAnswer().getWord());
        } else {
            System.out.println("💀 ИГРА ОКОНЧЕНА! ВЫ ПРОИГРАЛИ! 💀");
            System.out.println("Правильное слово было: " + gameSession.getAnswer().getWord());
            System.out.println("Подсказка была: " + gameSession.getHint());
        }
    }
}
