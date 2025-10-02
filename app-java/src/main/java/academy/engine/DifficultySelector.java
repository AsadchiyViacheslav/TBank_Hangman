package academy.engine;

import academy.models.Difficulty;

import java.util.Scanner;

public class DifficultySelector {
    private final Scanner scanner;
    private static final int INDEX_OFFSET = 1; // сдвиг индекса для отображения пользователю

    public DifficultySelector(Scanner scanner) {
        this.scanner = scanner;
    }

    public Difficulty choose() {
        System.out.println("Выберите сложность (нажмите Enter для случайной):");
        Difficulty[] difficulties = Difficulty.values();
        for (int i = 0; i < difficulties.length; i++) {
            System.out.printf(" %d - %s%n", i + INDEX_OFFSET, difficulties[i].name());
        }
        System.out.print("Ваш выбор: ");
        String input = scanner.nextLine().trim();

        if (input.isEmpty()) {
            return null;
        }

        try {
            int choice = Integer.parseInt(input);
            if (choice >= 1 && choice <= difficulties.length) {
                return difficulties[choice - INDEX_OFFSET];
            }
        } catch (NumberFormatException ignored) {}

        System.out.println("Некорректный ввод — выбрана случайная сложность.");
        return null;
    }
}
