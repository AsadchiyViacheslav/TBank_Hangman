package academy.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HangmanStateTest {

    @Test
    public void testStageSelection_MaxAttempts8() {
        // maxAttempts = 8, ошибки от 0 до 8
        for (int mistakes = 0; mistakes <= 8; mistakes++) {
            String stage = HangmanState.getHangmanArt(mistakes, 8);
            assertNotNull(stage);
            assertTrue(stage.length() > 0, "Состояние не должно быть пустым");

            if (mistakes == 8) {
                assertTrue(stage.contains("RIP"), "При 8 ошибках должно быть RIP");
            }
        }
    }

    @Test
    public void testStageSelection_MistakesGreaterThanMax() {
        // ошибки больше maxAttempts
        String stage = HangmanState.getHangmanArt(10, 4);
        assertTrue(stage.contains("RIP"));
    }

}
