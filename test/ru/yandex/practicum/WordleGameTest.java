package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WordleGameTest {
    private WordleGame game;

    @BeforeEach
    void setUp() {
        PrintWriter log = new PrintWriter(System.out, true);
        WordleDictionary dictionary = new WordleDictionary(
                List.of("касса", "каска", "маска", "сосна", "башня"), log);
        game = new WordleGame(dictionary, log, "маска");
    }

    @Test
    void countsEachLetterOnlyOnceAndPrioritizesExactMatches() {
        assertEquals("^++-+", WordleGame.compare("касса", "маска"));
        assertEquals("+++-+", WordleGame.compare("касса", "каска"));
        assertEquals("+^-^-", WordleGame.compare("гонец", "герой"));
    }

    @Test
    void rejectsInvalidInputWithoutSpendingAttempts() {
        for (String invalid : List.of("", "apple", "дом", "абв-ю", "абвгде")) {
            assertThrows(InvalidWordException.class, () -> game.guess(invalid));
        }
        assertThrows(WordNotFoundInDictionary.class, () -> game.guess("герой"));
        assertEquals(6, game.getRemainingSteps());
    }

    @Test
    void keepsConstraintsFromBothGuesses() throws Exception {
        PrintWriter log = new PrintWriter(System.out, true);
        List<String> words = List.of("маска", "ласка", "каска");
        WordleGame round = new WordleGame(new WordleDictionary(words, log), log, "маска");
        assertEquals("-++++", round.guess("ласка"));
        assertEquals(List.of("маска", "каска"), round.remainingCandidates());
        assertEquals("-++++", round.guess("каска"));
        assertEquals(List.of("маска"), round.remainingCandidates());
    }

    @Test
    void suggestsOnlyWordsConsistentWithAllPreviousGuesses() throws Exception {
        String first = game.guess("сосна");
        String second = game.guess("касса");
        String suggestion = game.suggestWord();
        assertEquals(first, WordleGame.compare("сосна", suggestion));
        assertEquals(second, WordleGame.compare("касса", suggestion));
        assertEquals("маска", suggestion);
        assertEquals(4, game.getRemainingSteps());
        assertEquals("+++++", game.guess(suggestion));
        assertTrue(game.isWon());
        assertTrue(game.isFinished());
        assertThrows(IllegalStateException.class, game::suggestWord);
    }

    @Test
    void endsAfterTheSixthUnsuccessfulGuess() throws Exception {
        for (int i = 0; i < 6; i++) {
            assertFalse(game.isFinished());
            game.guess("сосна");
        }
        assertTrue(game.isFinished());
        assertFalse(game.isWon());
        assertEquals(0, game.getRemainingSteps());
        assertThrows(IllegalStateException.class, () -> game.guess("маска"));
    }
}
