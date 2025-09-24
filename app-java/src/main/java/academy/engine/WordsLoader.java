package academy.engine;

import academy.models.Category;
import academy.models.Difficulty;
import academy.models.WordEntry;
import org.yaml.snakeyaml.Yaml;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WordsLoader {
    private static final String DEFAULT_RESOURCE = "words.yml";

    public static Map<Category, Map<Difficulty, List<WordEntry>>> load(String path) {
        try (InputStream inputStream = getInputStream(path)) {
            if (inputStream == null) {
                throw new RuntimeException("Файл словаря не найден: " + (path == null ? DEFAULT_RESOURCE : path));
            }

            Yaml yaml = new Yaml();
            Map<String, Object> rawData = yaml.load(inputStream);

            if (rawData == null || rawData.isEmpty()) {
                throw new RuntimeException("Словарь пустой или имеет неверный формат");
            }

            Map<Category, Map<Difficulty, List<WordEntry>>> dictionary = new HashMap<>();

            for (Map.Entry<String, Object> catEntry : rawData.entrySet()) {
                Category category;
                try {
                    category = Category.valueOf(catEntry.getKey());
                } catch (IllegalArgumentException e) {
                    throw new RuntimeException("Неизвестная категория: " + catEntry.getKey());
                }

                Map<String, List<Map<String, String>>> diffMap;
                try {
                    diffMap = (Map<String, List<Map<String, String>>>) catEntry.getValue();
                } catch (ClassCastException e) {
                    throw new RuntimeException("Некорректный формат данных для категории: " + catEntry.getKey());
                }

                Map<Difficulty, List<WordEntry>> wordsByDiff = new HashMap<>();
                for (Map.Entry<String, List<Map<String, String>>> diffEntry : diffMap.entrySet()) {
                    Difficulty difficulty;
                    try {
                        difficulty = Difficulty.valueOf(diffEntry.getKey());
                    } catch (IllegalArgumentException e) {
                        throw new RuntimeException("Неизвестная сложность: " + diffEntry.getKey());
                    }

                    List<WordEntry> words = new ArrayList<>();
                    for (Map<String, String> wordData : diffEntry.getValue()) {
                        String word = wordData.get("word");
                        String hint = wordData.get("hint");

                        if (word == null || hint == null) {
                            throw new RuntimeException("Отсутствует слово или подсказка для " +
                                category + " / " + difficulty);
                        }

                        words.add(new WordEntry(word, hint));
                    }
                    wordsByDiff.put(difficulty, words);
                }

                dictionary.put(category, wordsByDiff);
            }

            return dictionary;
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при загрузке словаря: " + e.getMessage(), e);
        }
    }

    private static InputStream getInputStream(String path) {
        try {
            if (path != null) {
                return new FileInputStream(path);
            } else {
                return WordsLoader.class.getClassLoader().getResourceAsStream(DEFAULT_RESOURCE);
            }
        } catch (Exception e) {
            return null;
        }
    }
}
