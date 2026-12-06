package JavaW.Practice7;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class Task4 {
    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("p7-task4");
        Path file = dir.resolve("catalog.txt");
        Files.writeString(file, "CS101|Основы Java\nCS201|Коллекции\nCS301|Многопоточность\n",
                StandardCharsets.UTF_8);

        System.out.println("--- правильное владение: try-with-resources ---");
        try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
            System.out.println("строк в файле: " + lines.count());
        }
        System.out.println("поток закрыт вместе с файловым дескриптором");

        System.out.println("--- ошибочный возврат stream наружу ---");
        Stream<String> leaked = openLines(file);
        System.out.println("строк без закрытия: " + leaked.count());
        leaked.close();
        System.out.println("поток пришлось закрыть вручную: владелец — вызывающий код");
        try {
            leaked.count();
        } catch (IllegalStateException e) {
            System.out.println("повторное использование после close: " + e.getMessage());
        }

        System.out.println("--- закрытие до возврата ---");
        Stream<String> broken = closedBeforeReturn(file);
        try {
            broken.count();
        } catch (IllegalStateException e) {
            System.out.println("stream закрыт методом: " + e.getMessage());
        }
        System.out.println("ресурсом владеет тот, кто открыл поток; возвращать Stream без передачи владения нельзя");
    }

    static Stream<String> openLines(Path file) throws IOException {
        return Files.lines(file, StandardCharsets.UTF_8);
    }

    static Stream<String> closedBeforeReturn(Path file) throws IOException {
        try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
            return lines.filter(line -> !line.isBlank());
        }
    }
}
