package JavaW.Practice4;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

public class Task14 {
    static class TestKit {
        static int passed = 0;
        static int failed = 0;

        static void assertEquals(Object expected, Object actual, String name) {
            if ((expected == null && actual == null) || (expected != null && expected.equals(actual))) {
                passed++;
                System.out.println("[OK] " + name);
            } else {
                failed++;
                System.out.println("[FAIL] " + name + " | expected=" + expected + ", actual=" + actual);
            }
        }

        static <T extends Throwable> T assertThrows(Class<T> exClass, Runnable action, String name) {
            try {
                action.run();
                failed++;
                System.out.println("[FAIL] " + name + " | ожидалось исключение " + exClass.getSimpleName());
                return null;
            } catch (Throwable t) {
                if (exClass.isInstance(t)) {
                    passed++;
                    System.out.println("[OK] " + name + " | поймано " + t.getClass().getSimpleName());
                    return exClass.cast(t);
                } else {
                    failed++;
                    System.out.println("[FAIL] " + name + " | ожидалось " + exClass.getSimpleName() + ", поймано " + t.getClass().getSimpleName());
                    return null;
                }
            }
        }

        static void summary() {
            System.out.println("\n--- ИТОГ ---");
            System.out.println("Пройдено: " + passed + ", Провалено: " + failed);
        }
    }

    // Ошибка импорта с контекстом и цепочкой
    static class ImportException extends IOException {
        public ImportException(String message) {
            super(message);
        }

        public ImportException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    // Ресурс, имитирующий закрытие с ошибкой (для демонстрации suppressed)
    static class ProblematicReader implements AutoCloseable {
        private final Reader reader;
        private boolean failOnClose;

        public ProblematicReader(Reader reader, boolean failOnClose) {
            this.reader = reader;
            this.failOnClose = failOnClose;
        }

        public List<String> readAllLines() throws IOException {
            List<String> lines = new ArrayList<>();
            BufferedReader br = new BufferedReader(reader);
            String line;
            int num = 0;
            while ((line = br.readLine()) != null) {
                num++;
                // Имитация malformed-записи
                if (line.contains("MALFORMED")) {
                    throw new ImportException("Malformed record at line " + num + ": " + line);
                }
                lines.add(line);
            }
            return lines;
        }

        @Override
        public void close() throws IOException {
            if (failOnClose) {
                throw new IOException("Ошибка при закрытии ProblematicReader");
            }
            if (reader != null) {
                reader.close();
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Задание 14: Чтение с помощью Reader, обработка malformed и suppressed ===");

        // 1) Корректный импорт
        String dataOk = "CS101,Математика\nCS102,Физика";
        try (ProblematicReader r = new ProblematicReader(new StringReader(dataOk), false)) {
            List<String> res = r.readAllLines();
            System.out.println("1) Успешно прочитано: " + res);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 2) Malformed-запись -> ImportException
        String dataBad = "CS101,OK\nMALFORMED,Битые_данные\nCS103,OK";
        try (ProblematicReader r = new ProblematicReader(new StringReader(dataBad), false)) {
            List<String> res = r.readAllLines();
            System.out.println("2) " + res);
        } catch (ImportException e) {
            System.out.println("2) Поймано ImportException: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 3) Malformed + ошибка при close -> основное исключение + suppressed
        String dataBad2 = "CS101,OK\nMALFORMED,ERROR";
        try (ProblematicReader r = new ProblematicReader(new StringReader(dataBad2), true)) {
            List<String> res = r.readAllLines();
            System.out.println("3) " + res);
        } catch (Exception e) {
            System.out.println("3) Основное: " + e);
            System.out.println("   suppressed.length=" + e.getSuppressed().length);
            for (Throwable t : e.getSuppressed()) {
                System.out.println("   suppressed: " + t);
            }
        }

        // 4) Ошибка только при close (без основного)
        String dataCloseErr = "CS101,Только_закрытие";
        try (ProblematicReader r = new ProblematicReader(new StringReader(dataCloseErr), true)) {
            List<String> res = r.readAllLines();
            System.out.println("4) Прочитано без основного исключения: " + res);
        } catch (Exception e) {
            System.out.println("4) Исключение при close: " + e);
            System.out.println("   suppressed=" + e.getSuppressed().length);
        }

        TestKit.summary();
    }
}
