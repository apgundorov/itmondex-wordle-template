package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryTest {
    private final PrintWriter log = new PrintWriter(System.out, true);

    @Test
    void normalizesFiltersAndDeduplicatesWords() {
        WordleDictionary dictionary = new WordleDictionary(
                List.of(" ЁЖИКИ ", "ежики", "ГЕРОЙ", "дом", "apple", "абв-ю", ""), log);
        assertEquals(List.of("ежики", "герой"), dictionary.copyWords());
        dictionary.copyWords().clear();
        assertTrue(dictionary.contains("ежики"));
    }

    @Test
    void rejectsDictionaryWithOnlyInvalidFiveCharacterWords() {
        assertThrows(IllegalStateException.class,
                () -> new WordleDictionary(List.of("apple", "абв-ю", "абвг1"), log));
    }

    @Test
    void rejectsDictionaryWithoutSuitableWords() {
        assertThrows(IllegalStateException.class,
                () -> new WordleDictionary(List.of("дом", "apple"), log));
    }
}
