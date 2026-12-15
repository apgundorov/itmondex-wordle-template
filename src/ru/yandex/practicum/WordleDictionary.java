package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

public class WordleDictionary {
    private static final Pattern WORD = Pattern.compile("[а-я]{5}");

    private final Set<String> words;

    public WordleDictionary(List<String> lines, PrintWriter log) {
        words = new LinkedHashSet<>();
        for (String line : lines) {
            String word = normalize(line);
            if (isValidWord(word)) {
                words.add(word);
            }
        }
        if (words.isEmpty()) {
            throw new IllegalStateException("В словаре нет подходящих пятибуквенных слов.");
        }
        log.println("Слов в игровом словаре: " + words.size());
    }

    static String normalize(String word) {
        return word.strip().toLowerCase(Locale.ROOT).replace('ё', 'е');
    }

    static boolean isValidWord(String word) {
        return WORD.matcher(word).matches();
    }

    boolean contains(String word) {
        return words.contains(word);
    }

    List<String> copyWords() {
        return new ArrayList<>(words);
    }

    static String randomWord(List<String> options) {
        return options.get(ThreadLocalRandom.current().nextInt(options.size()));
    }
}
