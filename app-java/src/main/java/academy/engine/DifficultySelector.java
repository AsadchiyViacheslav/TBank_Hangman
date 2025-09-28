package academy.engine;

import academy.models.Difficulty;

import java.util.Scanner;

public class DifficultySelector {
    private final Scanner scanner;

    public DifficultySelector(Scanner scanner) {
        this.scanner = scanner;
    }

    public Difficulty choose() {
        System.out.println("Выберите сложность (нажмите Enter для случайной):");
        Difficulty[] difficulties = Difficulty.values();
        for (int i = 0; i < difficulties.length; i++) {
            System.out.printf(" %d - %s%n", i + 1, difficulties[i].name());
        }
        System.out.print("Ваш выбор: ");
        String input = scanner.nextLine().trim();

        if (input.isEmpty()) {
            return null;
        }

        try {
            int choice = Integer.parseInt(input);
            if (choice >= 1 && choice <= difficulties.length) {
                return difficulties[choice - 1];
            }
        } catch (NumberFormatException ignored) {}

        System.out.println("Некорректный ввод — выбрана случайная сложность.");
        return null;
    }
}
