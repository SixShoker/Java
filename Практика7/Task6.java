package JavaW.Practice7;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class Task6 {
    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("p7-task6");
        Path target = dir.resolve("catalog.txt");
        Files.writeString(target, "старый каталог\n", StandardCharsets.UTF_8);

        Path temp = Files.createTempFile(dir, "catalog-", ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
            writer.write("новый каталог\n");
            writer.write("CS101|Основы Java\n");
            writer.flush();
        }
        System.out.println("временный файл закрыт: " + temp);
        System.out.println("до замены: " + Files.readString(target, StandardCharsets.UTF_8).trim());
        System.out.println("временный файл рядом с целевым: " + temp.getParent().equals(target.getParent()));

        replace(temp, target, true);
        System.out.println("после замены: " + Files.readString(target, StandardCharsets.UTF_8).lines().count() + " строк");
        System.out.println("временный файл существует: " + Files.exists(temp));

        Path second = dir.resolve("second.txt");
        Files.writeString(second, "старая версия\n", StandardCharsets.UTF_8);
        Path secondTemp = Files.createTempFile(dir, "second-", ".tmp");
        Files.writeString(secondTemp, "новая версия\n", StandardCharsets.UTF_8);
        replace(secondTemp, second, false);
        System.out.println("fallback без atomic move: " + Files.readString(second, StandardCharsets.UTF_8).trim());
    }

    static void replace(Path temp, Path target, boolean allowAtomic) throws IOException {
        if (allowAtomic) {
            try {
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("atomic move выполнен");
                return;
            } catch (AtomicMoveNotSupportedException | FileAlreadyExistsException e) {
                System.out.println("atomic move недоступен: " + e.getClass().getSimpleName());
            }
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("выполнен обычный move с REPLACE_EXISTING");
    }
}
