package JavaW.Practice8;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class Task2 {
    public static void main(String[] args) {
        List<Course> courses = List.of(
                new Course("CS101", List.of(new Module("  Основы Java "), new Module("Коллекции"))),
                new Course("CS201", List.of(new Module("коллекции"), new Module("  ПОТОКИ  "))),
                new Course("CS301", List.of(new Module("Основы Java"), new Module("Многопоточность"))),
                new Course("CS401", List.of(new Module("потоки"), new Module("Сети"))));

        List<String> uniqueTopics = courses.stream()
                .flatMap(course -> course.modules().stream())
                .map(module -> normalize(module.topic()))
                .distinct()
                .sorted()
                .toList();
        System.out.println("уникальные нормализованные темы: " + uniqueTopics);

        Map<String, Set<String>> reverseIndex = courses.stream()
                .flatMap(course -> course.modules().stream()
                        .map(module -> Map.entry(normalize(module.topic()), course.code())))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        TreeMap::new,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toCollection(TreeSet::new))));
        System.out.println("обратный индекс topic -> courses:");
        reverseIndex.forEach((topic, codes) -> System.out.println("  " + topic + " -> " + codes));
        System.out.println("вложенные списки вручную не создавались: один flatMap на поток курсов");
    }

    static String normalize(String topic) {
        return topic.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    record Module(String topic) {
    }

    record Course(String code, List<Module> modules) {
    }
}
