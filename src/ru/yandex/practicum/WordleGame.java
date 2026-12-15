package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

public class WordleGame {
    private static final int MAX_STEPS = 6;
    private static final String WINNING_FEEDBACK = "+++++";

    private final String answer;
    private final WordleDictionary dictionary;
    private final PrintWriter log;
    private final List<String> candidates;
    private int steps = MAX_STEPS;
    private boolean won;

    public WordleGame(WordleDictionary dictionary, PrintWriter log) {
        this(dictionary, log, WordleDictionary::randomWord);
    }

    WordleGame(WordleDictionary dictionary, PrintWriter log, String answer) {
        this(dictionary, log, words -> answer);
    }

    private WordleGame(WordleDictionary dictionary, PrintWriter log, Function<List<String>, String> selectAnswer) {
        candidates = dictionary.copyWords();
        answer = selectAnswer.apply(candidates);
        if (!dictionary.contains(answer)) {
            throw new IllegalArgumentException("Недопустимое загаданное слово.");
        }
        this.dictionary = dictionary;
        this.log = log;
        log.println("Начало игры. Попыток: " + steps + ", вариантов: " + candidates.size());
    }

    public String guess(String input) throws InvalidWordException, WordNotFoundInDictionary {
        requireActiveGame();
        String word = WordleDictionary.normalize(input);
        if (!WordleDictionary.isValidWord(word)) {
            throw new InvalidWordException("Введите слово из пяти русских букв.");
        }
        if (!dictionary.contains(word)) {
            throw new WordNotFoundInDictionary("Такого слова нет в словаре.");
        }

        won = word.equals(answer);
        String feedback = won ? WINNING_FEEDBACK : compare(word, answer);
        steps--;
        // Каждый ход оставляет только слова, которые дали бы ту же подсказку.
        candidates.removeIf(candidate -> !compare(word, candidate).equals(feedback));
        if (!candidates.contains(answer)) {
            throw new IllegalStateException("Загаданное слово исключено из вариантов ответа.");
        }
        log.println(new StringBuilder("Ход ").append(MAX_STEPS - steps)
                .append(": ").append(word).append(" → ").append(feedback)
                .append(", осталось попыток: ").append(steps)
                .append(", вариантов: ").append(candidates.size()));
        return feedback;
    }

    public String suggestWord() {
        requireActiveGame();
        return WordleDictionary.randomWord(candidates);
    }

    List<String> remainingCandidates() {
        return List.copyOf(candidates);
    }

    public int getRemainingSteps() {
        return steps;
    }

    public boolean isWon() {
        return won;
    }

    public boolean isFinished() {
        return won || steps == 0;
    }

    public String getAnswer() {
        return answer;
    }

    private void requireActiveGame() {
        if (isFinished()) {
            throw new IllegalStateException("Игра уже завершена.");
        }
    }

    static String compare(String guess, String answer) {
        char[] remaining = answer.toCharArray();
        char[] feedback = new char[guess.length()];
        Arrays.fill(feedback, '-');
        for (int i = 0; i < guess.length(); i++) {
            if (guess.charAt(i) == remaining[i]) {
                feedback[i] = '+';
                remaining[i] = 0;
            }
        }
        for (int i = 0; i < guess.length(); i++) {
            if (feedback[i] == '+') {
                continue;
            }
            for (int j = 0; j < remaining.length; j++) {
                if (guess.charAt(i) == remaining[j]) {
                    feedback[i] = '^';
                    remaining[j] = 0;
                    break;
                }
            }
        }
        return new String(feedback);
    }
}
