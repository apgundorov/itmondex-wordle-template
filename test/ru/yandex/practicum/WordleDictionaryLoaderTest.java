package ru.yandex.practicum;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryLoaderTest {
    @TempDir
    Path directory;

    private final WordleDictionaryLoader loader =
            new WordleDictionaryLoader(new PrintWriter(System.out, true));

    @Test
    void readsUtf8AndKeepsSuitableWordsThroughoutTheFile() throws Exception {
        Path file = directory.resolve("words.txt");
        Files.write(file, List.of("ГЕРОЙ", "абажур", "ЁЖИКИ"), StandardCharsets.UTF_8);
        assertEquals(List.of("герой", "ежики"), loader.load(file).copyWords());
    }

    @Test
    void startsGameWithOnlyTheSuppliedDictionary() throws IOException {
        Path file = directory.resolve("single.txt");
        Files.writeString(file, "АКТЁР", StandardCharsets.UTF_8);
        WordleGame game = new WordleGame(loader.load(file), new PrintWriter(System.out, true));
        assertEquals("актер", game.getAnswer());
        assertEquals("актер", game.suggestWord());
    }

    @Test
    void reportsMissingAndEmptyFiles() throws Exception {
        assertThrows(IOException.class, () -> loader.load(directory.resolve("missing.txt")));
        Path file = Files.createFile(directory.resolve("empty.txt"));
        assertThrows(IllegalStateException.class, () -> loader.load(file));
    }
}
