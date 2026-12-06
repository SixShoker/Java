package JavaW.Practice6;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Task3 {
    static final Pattern COURSE_CODE = Pattern.compile("^([A-Z]+)-(\\d{3})$");

    public static void main(String[] args) {
        String[] samples = {
                "JAVA-101", "PY-007", "A-000",
                "JAVA-10", "JAVA-1012", "java-101",
                " JAVA-101", "JAVA-101 ", "JAVA- 101",
                "JAVA\t101", "ЖАВА-101", "ÉCO-101", "JAVA-01x", "JAVA-101\n", ""
        };

        System.out.println("таблица валидности (matcher.matches требует совпадения всей строки)");
        System.out.printf("%-14s %-6s %-8s %-7s%n", "значение", "valid", "prefix", "number");
        for (String s : samples) {
            Matcher m = COURSE_CODE.matcher(s);
            if (m.matches()) {
                System.out.printf("%-14s %-6s %-8s %-7s%n", "\"" + printable(s) + "\"", "да", m.group(1), m.group(2));
            } else {
                System.out.printf("%-14s %-6s%n", "\"" + printable(s) + "\"", "нет");
            }
        }

        String text = "Курс JAVA-101 стартует 01.04.2026";
        System.out.println("find() шаблона с якорями: " + COURSE_CODE.matcher(text).find());
        Matcher loose = Pattern.compile("([A-Z]+)-(\\d{3})").matcher(text);
        System.out.println("find() без якорей: " + loose.find() + ", найдено: " + loose.group());
        System.out.println("matches() на всём тексте: " + COURSE_CODE.matcher(text).matches());
        System.out.println("частичное совпадение запрещено: якоря ^...$ и matches требуют всей строки");

        try {
            COURSE_CODE.matcher(null).matches();
        } catch (NullPointerException e) {
            System.out.println("matcher(null).matches() -> NullPointerException: " + e.getMessage());
        }
    }

    static String printable(String s) {
        return s.replace("\n", "\\n").replace("\t", "\\t").replace(" ", "␣");
    }
}
