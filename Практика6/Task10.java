package JavaW.Practice6;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class Task10 {
    static final DateTimeFormatter STRICT_RU =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {
        String[] inputs = { "15.04.2026", "01.01.2026", "31.02.2026", "29.02.2027", "31.13.2026",
                "15.4.2026", "15.04.26", "15.04.2026 extra", "", "карандаш" };

        for (String in : inputs) {
            try {
                System.out.println("\"" + in + "\" -> " + LocalDate.parse(in, STRICT_RU));
            } catch (DateTimeParseException e) {
                System.out.println("\"" + in + "\" -> DateTimeParseException");
                System.out.println("    сообщение: " + e.getMessage());
                System.out.println("    исходное значение: " + e.getParsedString() + ", errorIndex=" + e.getErrorIndex());
                System.out.println("    причина: " + (e.getCause() == null ? "нет, ошибка уже описана в сообщении" : e.getCause()));
            }
        }

        System.out.println("--- контраст режимов ---");
        try {
            DateTimeFormatter smart = DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.SMART);
            System.out.println("SMART на 31.02.2026 -> " + LocalDate.parse("31.02.2026", smart)
                    + " (маскирует невозможную дату)");
        } catch (DateTimeParseException e) {
            System.out.println("SMART на 31.02.2026 -> " + e.getMessage());
        }

        try {
            DateTimeFormatter yearOfEra = DateTimeFormatter.ofPattern("dd.MM.yyyy").withResolverStyle(ResolverStyle.STRICT);
            System.out.println("yyyy + STRICT -> " + LocalDate.parse("15.04.2026", yearOfEra));
        } catch (DateTimeParseException e) {
            System.out.println("yyyy + STRICT -> поймано: " + e.getCause());
            System.out.println("в STRICT берём uuuu (year), yyyy (year-of-era) требует era");
        }
    }
}
