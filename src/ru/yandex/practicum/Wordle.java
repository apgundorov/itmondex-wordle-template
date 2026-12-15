package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class Wordle {
    public static void main(String[] args) {
        try (PrintWriter log = new PrintWriter(Files.newBufferedWriter(
                Path.of("wordle.log"), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND), true)) {
            try {
                WordleDictionary dictionary = new WordleDictionaryLoader(log).load(Path.of("words_ru.txt"));
                BufferedReader input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
                play(new WordleGame(dictionary, log), input, System.out);
            } catch (Exception exception) {
                exception.printStackTrace(log);
                System.out.println("Игра прервана. Подробности в wordle.log.");
            }
            if (log.checkError()) {
                System.out.println("Не удалось записать журнал игры.");
            }
        } catch (IOException | RuntimeException exception) {
            System.out.println("Не удалось открыть журнал игры.");
        }
    }

    static void play(WordleGame game, BufferedReader input, PrintStream output) throws IOException {
        output.println("Угадайте слово из пяти русских букв. Пустая строка — ход с подсказкой.");
        while (!game.isFinished()) {
            output.println("Осталось попыток: " + game.getRemainingSteps() + ". Введите слово:");
            String word = input.readLine();
            if (word == null) {
                output.println("Ввод завершён.");
                break;
            }
            if (word.isEmpty()) {
                word = game.suggestWord();
                output.println("Подсказка: " + word);
            }
            try {
                output.println(game.guess(word));
            } catch (InvalidWordException | WordNotFoundInDictionary exception) {
                output.println(exception.getMessage());
            }
        }
        if (game.isWon()) {
            output.println("Вы угадали!");
        } else if (game.isFinished()) {
            output.println("Попытки закончились.");
        }
        output.println("Загаданное слово: " + game.getAnswer());
    }
}
