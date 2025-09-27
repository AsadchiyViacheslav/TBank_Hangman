package academy.models;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public class WordEntry {
    private final String word;
    private final String hint;

    public WordEntry(String word, String hint) {
        this.word = word.toLowerCase();
        this.hint = hint;
    }
}
