package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WordleTest {
    private WordleGame game;

    @BeforeEach
    void setUp() {
        PrintWriter log = new PrintWriter(System.out, true);
        game = new WordleGame(new WordleDictionary(List.of("актёр", "герой"), log), log, "актер");
    }

    @Test
    void keepsPlayingAfterInvalidInput() throws Exception {
        String output = play("apple\nбаран\n АКТЁР \n");
        assertTrue(output.contains("Введите слово из пяти русских букв."));
        assertTrue(output.contains("Такого слова нет в словаре."));
        assertTrue(output.contains("+++++"));
        assertTrue(output.contains("Вы угадали!"));
    }

    @Test
    void rejectsWhitespaceWithoutUsingAHintOrAttempt() throws Exception {
        String output = play("   \n\t\n");
        assertTrue(output.contains("Введите слово из пяти русских букв."));
        assertFalse(output.contains("Подсказка:"));
        assertEquals(6, game.getRemainingSteps());
    }

    @Test
    void playsSuggestedWordsOnEnter() throws Exception {
        String output = play("\n\n");
        assertTrue(output.contains("Подсказка: "));
        assertTrue(output.contains("Вы угадали!"));
    }

    @Test
    void endsOnEof() throws Exception {
        String output = play("");
        assertTrue(output.contains("Ввод завершён."));
        assertTrue(output.contains("Загаданное слово: актер"));
    }

    @Test
    void reportsLossAfterSixGuesses() throws Exception {
        String output = play("герой\n".repeat(6));
        assertTrue(output.contains("Попытки закончились."));
        assertTrue(output.contains("Загаданное слово: актер"));
    }

    private String play(String input) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream output = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            Wordle.play(game, new BufferedReader(new StringReader(input)), output);
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }
}
