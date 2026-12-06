package JavaW.Practice7;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.CRC32;

public class Task9 {
    static final int MAGIC = 0x43485542;
    static final int CURRENT_VERSION = 2;
    static final int MAX_RECORDS = 10_000;
    static final int MAX_PAYLOAD = 10_000_000;

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("p7-task9");

        Path v2File = dir.resolve("catalog-v2.bin");
        List<Course> v2 = List.of(
                new Course("CS101", "Основы Java", "BEGINNER", 40),
                new Course("CS201", "Коллекции", "INTERMEDIATE", 60));
        writeV2(v2File, v2);
        System.out.println("v2 прочитан: " + read(v2File));

        Path v1File = dir.resolve("catalog-v1.bin");
        writeV1(v1File, List.of(new LegacyCourse("CS101", "Основы Java", "BEGINNER", 5)));
        VersionedCatalog migrated = read(v1File);
        System.out.println("v1 миграция: версия файла=" + migrated.version()
                + ", 5 дней -> " + migrated.courses().get(0).hours() + " часов");

        Path futureFile = dir.resolve("catalog-v99.bin");
        writeRaw(futureFile, 99, payloadV2(v2));
        try {
            read(futureFile);
        } catch (IOException e) {
            System.out.println("будущая версия отклонена: " + e.getMessage());
        }

        Path corruptFile = dir.resolve("catalog-corrupt.bin");
        byte[] corrupt = Files.readAllBytes(v2File);
        corrupt[corrupt.length - 1] ^= 0x01;
        Files.write(corruptFile, corrupt);
        try {
            read(corruptFile);
        } catch (IOException e) {
            System.out.println("повреждение обнаружено до публикации: " + e.getMessage());
        }

        Path truncatedFile = dir.resolve("catalog-truncated.bin");
        byte[] source = Files.readAllBytes(v2File);
        Files.write(truncatedFile, Arrays.copyOf(source, source.length - 3));
        try {
            read(truncatedFile);
        } catch (IOException e) {
            System.out.println("обрезанный файл отклонён: " + e.getMessage());
        }
    }

    static void writeV1(Path file, List<LegacyCourse> courses) throws IOException {
        writeRaw(file, 1, payloadV1(courses));
    }

    static void writeV2(Path file, List<Course> courses) throws IOException {
        writeRaw(file, 2, payloadV2(courses));
    }

    static void writeRaw(Path file, int version, byte[] payload) throws IOException {
        CRC32 crc = new CRC32();
        crc.update(ByteBuffer.allocate(4).putInt(version).array());
        crc.update(payload);
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(Files.newOutputStream(file)))) {
            out.writeInt(MAGIC);
            out.writeInt(version);
            out.writeLong(crc.getValue());
            out.writeInt(payload.length);
            out.write(payload);
        }
    }

    static byte[] payloadV1(List<LegacyCourse> courses) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(buffer)) {
            out.writeInt(courses.size());
            for (LegacyCourse course : courses) {
                out.writeUTF(course.code());
                out.writeUTF(course.title());
                out.writeUTF(course.level());
                out.writeInt(course.days());
            }
        }
        return buffer.toByteArray();
    }

    static byte[] payloadV2(List<Course> courses) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(buffer)) {
            out.writeInt(courses.size());
            for (Course course : courses) {
                out.writeUTF(course.code());
                out.writeUTF(course.title());
                out.writeUTF(course.level());
                out.writeInt(course.hours());
            }
        }
        return buffer.toByteArray();
    }

    static VersionedCatalog read(Path file) throws IOException {
        int magic;
        int version;
        long expectedChecksum;
        byte[] payload;
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {
            try {
                magic = in.readInt();
                version = in.readInt();
                expectedChecksum = in.readLong();
                int length = in.readInt();
                if (length < 0 || length > MAX_PAYLOAD) {
                    throw new IOException("некорректная длина payload: " + length);
                }
                payload = in.readNBytes(length);
                if (payload.length != length) {
                    throw new IOException("файл обрезан: ожидалось " + length + " байт payload");
                }
            } catch (EOFException e) {
                throw new IOException("файл обрезан в заголовке", e);
            }
        }
        if (magic != MAGIC) {
            throw new IOException("неверный magic header: 0x" + Integer.toHexString(magic));
        }
        CRC32 crc = new CRC32();
        crc.update(ByteBuffer.allocate(4).putInt(version).array());
        crc.update(payload);
        if (crc.getValue() != expectedChecksum) {
            throw new IOException("checksum не совпал: ожидалось " + expectedChecksum
                    + ", получено " + crc.getValue());
        }
        if (version > CURRENT_VERSION) {
            throw new IOException("будущая версия " + version + " не читается как версия " + CURRENT_VERSION);
        }
        if (version < 1) {
            throw new IOException("неизвестная версия " + version);
        }
        return new VersionedCatalog(version, parse(version, payload));
    }

    static List<Course> parse(int version, byte[] payload) throws IOException {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(payload))) {
            try {
                int count = in.readInt();
                if (count < 0 || count > MAX_RECORDS) {
                    throw new IOException("некорректное количество записей: " + count);
                }
                List<Course> courses = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    String code = in.readUTF();
                    String title = in.readUTF();
                    String level = in.readUTF();
                    int hours;
                    if (version == 1) {
                        int days = in.readInt();
                        hours = Math.multiplyExact(days, 8);
                    } else {
                        hours = in.readInt();
                    }
                    courses.add(new Course(code, title, level, hours));
                }
                return List.copyOf(courses);
            } catch (EOFException e) {
                throw new IOException("payload обрезан", e);
            }
        }
    }

    record LegacyCourse(String code, String title, String level, int days) {
    }

    record Course(String code, String title, String level, int hours) {
    }

    record VersionedCatalog(int version, List<Course> courses) {
    }
}
