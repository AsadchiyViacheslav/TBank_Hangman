package academy.engine;

import academy.models.Category;

import java.util.Scanner;

public class CategorySelector {
    private final Scanner scanner;

    public CategorySelector(Scanner scanner) {
        this.scanner = scanner;
    }

    public Category choose() {
        System.out.println("Выберите категорию (нажмите Enter для случайной):");
        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            System.out.printf(" %d - %s%n", i + 1, categories[i].name());
        }
        System.out.print("Ваш выбор: ");
        String input = scanner.nextLine().trim();

        if (input.isEmpty()) {
            return null;
        }

        try {
            int choice = Integer.parseInt(input);
            if (choice >= 1 && choice <= categories.length) {
                return categories[choice - 1];
            }
        } catch (NumberFormatException ignored) {}

        System.out.println("Некорректный ввод — выбрана случайная категория.");
        return null;
    }
}
