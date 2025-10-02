package academy.engine;

import academy.models.Category;
import academy.models.Difficulty;
import academy.models.WordEntry;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;


public class WordsLoader {
    private static final ObjectMapper YAML_MAPPER = new ObjectMapper(new YAMLFactory());
    private static final String WORDS_FILE = "/words.yml";

    private static final String WORD_KEY = "word";
    private static final String HINT_KEY = "hint";

    public Map<Category, Map<Difficulty, List<WordEntry>>> loadWords() {
        try (InputStream inputStream = getClass().getResourceAsStream(WORDS_FILE)) {
            if (inputStream == null) {
                throw new IllegalStateException("Файл со словами не найден, путь: " + WORDS_FILE);
            }

            Map<String, Object> yamlData = YAML_MAPPER.readValue(inputStream, Map.class);
            return parseWordsData(yamlData);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка загрузки слов с файла: " + WORDS_FILE, e);
        }
    }

    private Map<Category, Map<Difficulty, List<WordEntry>>> parseWordsData(Map<String, Object> yamlData) {
        try {
            Map<Category, Map<Difficulty, List<WordEntry>>> result = new EnumMap<>(Category.class);

            for (Map.Entry<String, Object> categoryEntry : yamlData.entrySet()) {
                Category category = Category.valueOf(categoryEntry.getKey());
                Map<String, Object> difficultiesMap = (Map<String, Object>) categoryEntry.getValue();
                Map<Difficulty, List<WordEntry>> difficultyMap = new EnumMap<>(Difficulty.class);

                for (Map.Entry<String, Object> difficultyEntry : difficultiesMap.entrySet()) {
                    Difficulty difficulty = Difficulty.valueOf(difficultyEntry.getKey());
                    List<Map<String, String>> wordsList = (List<Map<String, String>>) difficultyEntry.getValue();
                    List<WordEntry> wordEntries = new ArrayList<>();

                    for (Map<String, String> wordData : wordsList) {
                        String word = wordData.get(WORD_KEY);
                        String hint = wordData.get(HINT_KEY);
                        if (word == null || hint == null) {
                            throw new IllegalArgumentException(
                                "Некорректный формат YAML: отсутствует '" + WORD_KEY + "' или '" + HINT_KEY + "' для "
                                    + category + "/" + difficulty
                            );
                        }
                        wordEntries.add(new WordEntry(word, hint));
                    }

                    difficultyMap.put(difficulty, wordEntries);
                }

                result.put(category, difficultyMap);
            }

            return result;
        } catch (Exception e){
            throw new RuntimeException("Ошибка разбора YAML данных: " + e.getMessage(), e);
        }
    }
}
