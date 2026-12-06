package JavaW.Practice7;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

public class Task1 {
    static final String CATALOG = """
            CS101|Основы Java|BEGINNER|40
            CS201|Коллекции и потоки|INTERMEDIATE|60
            CS301|Многопоточность|ADVANCED|80
            """;

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("p7-task1");
        Path file = dir.resolve("catalog.txt");
        Files.writeString(file, CATALOG, StandardCharsets.UTF_8);
        String read = Files.readString(file, StandardCharsets.UTF_8);
        System.out.println("файл: " + file);
        System.out.println("записано и прочитано символов: " + read.length());
        System.out.println("строк: " + read.lines().count());

        System.out.println("--- отсутствующий файл ---");
        Path missing = dir.resolve("missing.txt");
        try {
            String data = Files.readString(missing, StandardCharsets.UTF_8);
            System.out.println("ложный успех: " + data.length());
        } catch (NoSuchFileException e) {
            System.out.println("NoSuchFileException: " + e.getFile());
            System.out.println("каталог не загружен, пустой результат не подменяет данные");
        }

        System.out.println("--- каталог вместо файла ---");
        Path asFile = Files.createDirectory(dir.resolve("catalog-dir"));
        try {
            String data = Files.readString(asFile, StandardCharsets.UTF_8);
            System.out.println("ложный успех: " + data.length());
        } catch (IOException e) {
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
            System.out.println("чтение остановлено, результат не опубликован");
        }
    }
}
