package JavaW.Practice7;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Task2 {
    static final String CATALOG = """
            CS101|Основы Java|BEGINNER|40
            CS201|Коллекции и потоки|INTERMEDIATE|60
            CS301|Многопоточность|ADVANCED|80
            """;

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("p7-task2");
        Path source = dir.resolve("catalog.txt");
        Path target = dir.resolve("catalog-report.txt");
        Files.writeString(source, CATALOG, StandardCharsets.UTF_8);

        long lines = 0;
        long chars = 0;
        try (BufferedReader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines++;
                chars += line.length();
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            writer.write("отчёт по каталогу");
            writer.newLine();
            writer.write("строк=" + lines + ", символов=" + chars);
            writer.newLine();
            try (BufferedReader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    writer.write(line.toUpperCase());
                    writer.newLine();
                }
            }
        }

        long bytes = Files.size(source);
        String result = Files.readString(target, StandardCharsets.UTF_8);
        System.out.println("исходный файл: " + source);
        System.out.println("байт в UTF-8: " + bytes);
        System.out.println("строк: " + lines + ", символов без разделителей строк: " + chars);
        System.out.println("граница bytes -> chars: декодер InputStreamReader собирает символы из байтов");
        System.out.println("кириллица в UTF-8 занимает два байта, поэтому байт больше, чем символов");
        System.out.println("отчёт записан: " + target);
        System.out.println("размер отчёта в символах: " + result.length());
        System.out.println("--- начало отчёта ---");
        result.lines().limit(4).forEach(System.out::println);
    }
}
