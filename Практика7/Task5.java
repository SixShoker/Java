package JavaW.Practice7;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Task5 {
    static final int MAGIC = 0x43485542;
    static final int VERSION = 1;
    static final int MAX_RECORDS = 10_000;

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("p7-task5");
        Path file = dir.resolve("catalog.bin");
        List<Course> courses = List.of(
                new Course("CS101", "Основы Java", 40, "BEGINNER"),
                new Course("CS201", "Коллекции и потоки", 60, "INTERMEDIATE"),
                new Course("CS301", "Многопоточность", 80, "ADVANCED"));
        writeCatalog(file, courses);
        System.out.println("записано записей: " + courses.size() + ", размер файла: " + Files.size(file) + " байт");
        System.out.println("прочитано: " + readCatalog(file));

        Path future = dir.resolve("future.bin");
        Files.copy(file, future);
        try (RandomAccessFile raf = new RandomAccessFile(future.toFile(), "rw")) {
            raf.seek(4);
            raf.writeInt(99);
        }
        try {
            readCatalog(future);
        } catch (IOException e) {
            System.out.println("будущая версия отклонена: " + e.getMessage());
        }

        Path truncated = dir.resolve("truncated.bin");
        byte[] all = Files.readAllBytes(file);
        Files.write(truncated, Arrays.copyOf(all, all.length - 7));
        try {
            readCatalog(truncated);
        } catch (IOException e) {
            System.out.println("обрезанный файл отклонён: " + e.getMessage());
        }

        Path badMagic = dir.resolve("bad-magic.bin");
        byte[] wrong = all.clone();
        wrong[0] = 0;
        Files.write(badMagic, wrong);
        try {
            readCatalog(badMagic);
        } catch (IOException e) {
            System.out.println("чужой формат отклонён: " + e.getMessage());
        }
    }

    static void writeCatalog(Path file, List<Course> courses) throws IOException {
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(Files.newOutputStream(file)))) {
            out.writeInt(MAGIC);
            out.writeInt(VERSION);
            out.writeInt(courses.size());
            for (Course course : courses) {
                out.writeUTF(course.code());
                out.writeUTF(course.title());
                out.writeInt(course.hours());
                out.writeUTF(course.level());
            }
        }
    }

    static List<Course> readCatalog(Path file) throws IOException {
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {
            try {
                int magic = in.readInt();
                if (magic != MAGIC) {
                    throw new IOException("неверный magic header: 0x" + Integer.toHexString(magic));
                }
                int version = in.readInt();
                if (version != VERSION) {
                    throw new IOException("неизвестная версия: " + version);
                }
                int count = in.readInt();
                if (count < 0 || count > MAX_RECORDS) {
                    throw new IOException("некорректное количество записей: " + count);
                }
                List<Course> result = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    String code = in.readUTF();
                    String title = in.readUTF();
                    int hours = in.readInt();
                    String level = in.readUTF();
                    result.add(new Course(code, title, hours, level));
                }
                return List.copyOf(result);
            } catch (EOFException e) {
                throw new IOException("файл обрезан, запись не дочитана", e);
            }
        }
    }

    record Course(String code, String title, int hours, String level) {
    }
}
