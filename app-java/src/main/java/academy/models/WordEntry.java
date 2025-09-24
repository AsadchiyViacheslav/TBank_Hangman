package academy.models;

public class WordEntry {
    private final String word;
    private final String hint;

    public WordEntry(String word, String hint) {
        this.word = word;
        this.hint = hint;
    }

    public String getWord() {
        return word;
    }

    public String getHint() {
        return hint;
    }
}
