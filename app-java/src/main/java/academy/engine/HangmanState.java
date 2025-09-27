package academy.engine;

public class HangmanState {
    private static final short MAX_STAGES = 8;

    private static final String[] HANGMAN_STAGES = {
        // 0 попытка
        """
          ________
          |/
          |
          |
          |
          |
          |
          |
          |
        __|________
        |         |
        """,
        // 1 попытка
        """
          ________
          |/     |
          |
          |
          |
          |
          |
          |
          |
        __|________
        |         |
        """,
        // 2 попытка
        """
          ________
          |/     |
          |     ( )
          |
          |
          |
          |
          |
          |
        __|________
        |         |
        """,
        // 3 попытка
        """
          ________
          |/     |
          |     ( )
          |      |
          |      |
          |      |
          |
          |
          |
        __|________
        |         |
        """,
        // 4 попытка
        """
          ________
          |/     |
          |     ( )
          |     _|
          |    / |
          |      |
          |
          |
          |
        __|________
        |         |
        """,
        // 5 попытка
        """
          ________
          |/     |
          |     ( )
          |     _|_
          |    / | \\\\
          |      |
          |
          |
          |
        __|________
        |         |
        """,
        // 6 попытка
        """
          ________
          |/     |
          |     ( )
          |     _|_
          |    / | \\\\
          |      |
          |     /
          |    /
          |
        __|________
        |         |
        """,
        // 7 попытка
        """
          ________
          |/     |
          |     ( )
          |     _|_
          |    / | \\\\
          |      |
          |     / \\\\
          |    /   \\\\
          |
        __|________
        |         |
        """,
        // 8 попытка
        """
          ________
          |/     |
          |     ( )
          |     _|_
          |    / | \\\\
          |      |
          |     / \\\\
          |    /   \\\\
          |
        __|________
        |         |

        * * * RIP * * *
        """
    };

    public static String getHangmanArt(int mistakes, int maxAttempts) {
        int gap = MAX_STAGES - maxAttempts;
        int stageIndex = Math.min(mistakes + gap, HANGMAN_STAGES.length - 1);
        return HANGMAN_STAGES[stageIndex];
    }

    public static boolean isGameOver(int mistakes, int maxAttempts) {
        return mistakes >= maxAttempts;
    }
}
