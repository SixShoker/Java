package JavaW.Practice6;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class Task13 {
    static final Locale SEARCH_LOCALE = Locale.ROOT;

    public static void main(String[] args) {
        String[] raw = { "  Java   Базовый ", "java базовый", "Java Базовый", "  PYTHON\tPRO ", "Python Pro" };

        Map<String, String> byKey = new LinkedHashMap<>();
        System.out.println("pipeline: strip -> схлопывание пробелов -> case folding по Locale.ROOT");
        for (String r : raw) {
            String display = displayValue(r);
            String key = searchKey(display);
            String previous = byKey.putIfAbsent(key, display);
            System.out.println("\"" + r + "\" -> display=\"" + display + "\", key=\"" + key + "\"");
            if (previous != null && !previous.equals(display)) {
                System.out.println("    КОНФЛИКТ: два разных display дают один ключ: \""
                        + previous + "\" и \"" + display + "\"");
            }
        }

        String wide = " Java ";
        System.out.println("trim длина: " + wide.trim().length() + " (U+2003 остаётся), strip длина: " + wide.strip().length());
        System.out.println("\"I\".toLowerCase(ROOT) = " + "I".toLowerCase(Locale.ROOT)
                + ", toLowerCase(tr-TR) = " + "I".toLowerCase(Locale.forLanguageTag("tr-TR")));
        System.out.println("поиск по ключу \"java базовый\" находит: " + byKey.get("java базовый"));
        System.out.println("фиксированная locale нужна: default может меняться от машины и сломать поиск");
        System.out.println("display хранится для пользователя, search key — только для поиска, путать их нельзя");
    }

    static String displayValue(String raw) {
        return raw.strip().replaceAll("\\s+", " ");
    }

    static String searchKey(String display) {
        return display.toLowerCase(SEARCH_LOCALE);
    }
}
