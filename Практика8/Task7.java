package JavaW.Practice8;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

public class Task7 {
    enum Level {
        BEGINNER, INTERMEDIATE, ADVANCED
    }

    public static void main(String[] args) {
        List<Course> courses = List.of(
                new Course("CS101", Level.BEGINNER),
                new Course("CS102", Level.BEGINNER),
                new Course("CS201", Level.INTERMEDIATE),
                new Course("CS202", Level.INTERMEDIATE),
                new Course("CS301", Level.ADVANCED),
                new Course("CS302", Level.ADVANCED));

        List<Enrollment> events = generate(100_000, courses);
        Report report = buildReport(events.iterator(), courses);

        System.out.println("обработано событий: " + 100_000 + " за один проход, повторного чтения нет");
        System.out.println("уникальных студентов: " + report.uniqueStudents());
        System.out.println("completion rate по курсам:");
        report.completion().forEach(course -> System.out.printf(Locale.ROOT,
                "  %s: %d/%d = %.3f%n",
                course.code(), course.completed(), course.enrolled(), course.rate()));
        System.out.println("top-3: " + report.top3());
        System.out.println("распределение по level: " + report.distribution());
        System.out.println("аномалий: " + report.anomalyCount()
                + ", сохранено первых: " + report.anomalies().size());
        report.anomalies().forEach(anomaly ->
                System.out.println("  событие #" + anomaly.index() + ": " + anomaly.reason()));
        System.out.println("память ограничена: map по курсам, set студентов, список аномалий capped at 20");
        System.out.println("Stream API уместен для финальной сортировки; агрегат за один проход яснее циклом");
    }

    static Report buildReport(Iterator<Enrollment> events, List<Course> courseList) {
        Map<String, Course> byCode = new HashMap<>();
        for (Course course : courseList) {
            byCode.put(course.code(), course);
        }
        Map<String, long[]> byCourse = new TreeMap<>();
        Map<Level, Long> distribution = new EnumMap<>(Level.class);
        Set<Long> students = new HashSet<>();
        List<Anomaly> anomalies = new ArrayList<>();
        long anomalyCount = 0;
        long index = 0;

        while (events.hasNext()) {
            Enrollment event = events.next();
            index++;
            Course course = byCode.get(event.courseCode());
            String reason = null;
            if (event.studentId() <= 0) {
                reason = "некорректный studentId: " + event.studentId();
            } else if (course == null) {
                reason = "неизвестный курс: " + event.courseCode();
            } else if (event.progress() < 0 || event.progress() > 100) {
                reason = "прогресс вне 0..100: " + event.progress();
            }
            if (reason != null) {
                anomalyCount++;
                if (anomalies.size() < 20) {
                    anomalies.add(new Anomaly(index, reason));
                }
                continue;
            }
            students.add(event.studentId());
            long[] aggregate = byCourse.computeIfAbsent(event.courseCode(), code -> new long[2]);
            aggregate[0]++;
            if (event.progress() >= 90) {
                aggregate[1]++;
            }
            distribution.merge(course.level(), 1L, Long::sum);
        }

        List<CourseCompletion> completion = byCourse.entrySet().stream()
                .map(entry -> new CourseCompletion(
                        entry.getKey(),
                        entry.getValue()[0],
                        entry.getValue()[1],
                        entry.getValue()[0] == 0 ? 0.0 : (double) entry.getValue()[1] / entry.getValue()[0]))
                .toList();

        List<String> top3 = completion.stream()
                .sorted(Comparator.comparingDouble(CourseCompletion::rate)
                        .reversed()
                        .thenComparing(CourseCompletion::code))
                .limit(3)
                .map(course -> course.code() + "="
                        + String.format(Locale.ROOT, "%.3f", course.rate()))
                .toList();

        Map<Level, Long> distributionCopy = new EnumMap<>(Level.class);
        distributionCopy.putAll(distribution);
        for (Level level : Level.values()) {
            distributionCopy.putIfAbsent(level, 0L);
        }

        return new Report(
                students.size(),
                List.copyOf(completion),
                List.copyOf(top3),
                Collections.unmodifiableMap(distributionCopy),
                List.copyOf(anomalies),
                anomalyCount);
    }

    static List<Enrollment> generate(int count, List<Course> courses) {
        Random random = new Random(42);
        List<Enrollment> events = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            long studentId = random.nextInt(20_000) + 1;
            Course course = courses.get(random.nextInt(courses.size()));
            int progress = random.nextInt(101);
            int slot = i % 30_000;
            if (slot == 0) {
                events.add(new Enrollment(studentId, "XX999", progress));
            } else if (slot == 10_000) {
                events.add(new Enrollment(-studentId, course.code(), progress));
            } else if (slot == 20_000) {
                events.add(new Enrollment(studentId, course.code(), 150));
            } else {
                events.add(new Enrollment(studentId, course.code(), progress));
            }
        }
        return events;
    }

    record Course(String code, Level level) {
    }

    record Enrollment(long studentId, String courseCode, int progress) {
    }

    record Anomaly(long index, String reason) {
    }

    record CourseCompletion(String code, long enrolled, long completed, double rate) {
    }

    record Report(
            long uniqueStudents,
            List<CourseCompletion> completion,
            List<String> top3,
            Map<Level, Long> distribution,
            List<Anomaly> anomalies,
            long anomalyCount) {
    }
}
