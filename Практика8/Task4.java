package JavaW.Practice8;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Task4 {
    public static void main(String[] args) {
        List<Course> courses = List.of(
                new Course("CS101", "BEGINNER", 40),
                new Course("CS102", "BEGINNER", 30),
                new Course("CS103", "BEGINNER", 50),
                new Course("CS201", "INTERMEDIATE", 60),
                new Course("CS202", "INTERMEDIATE", 70),
                new Course("CS301", "ADVANCED", 80),
                new Course("CS302", "ADVANCED", 100));

        Map<String, SummaryNumbers> aggregated = courses.stream()
                .collect(Collectors.groupingBy(
                        Course::level,
                        TreeMap::new,
                        Collectors.teeing(
                                Collectors.counting(),
                                Collectors.averagingInt(Course::duration),
                                SummaryNumbers::new)));

        List<LevelSummary> summaries = aggregated.entrySet().stream()
                .map(entry -> new LevelSummary(
                        entry.getKey(),
                        entry.getValue().count(),
                        entry.getValue().average()))
                .toList();

        summaries.forEach(summary -> System.out.println(
                summary.level()
                        + ": count=" + summary.count()
                        + ", average=" + String.format(Locale.ROOT, "%.2f", summary.averageDuration())));
        System.out.println("один проход по курсам: teeing объединяет counting и averagingInt в один downstream");
        System.out.println("summary object: " + summaries);
    }

    record Course(String code, String level, int duration) {
    }

    record SummaryNumbers(long count, double average) {
    }

    record LevelSummary(String level, long count, double averageDuration) {
    }
}
