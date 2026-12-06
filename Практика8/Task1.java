package JavaW.Practice8;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class Task1 {
    enum Level {
        BEGINNER, INTERMEDIATE, ADVANCED
    }

    static final Comparator<Course> ORDER = Comparator
            .comparing(Course::level)
            .thenComparingInt(Course::duration)
            .thenComparing(Course::code);

    public static void main(String[] args) {
        List<Course> base = List.of(
                new Course("CS301", Level.ADVANCED, 80),
                new Course("CS101", Level.BEGINNER, 40),
                new Course("CS201", Level.INTERMEDIATE, 60),
                new Course("CS102", Level.BEGINNER, 40),
                new Course("CS202", Level.INTERMEDIATE, 60),
                new Course("CS302", Level.ADVANCED, 80),
                new Course("CS103", Level.BEGINNER, 30),
                new Course("CS303", Level.ADVANCED, 90));

        List<Course> expected = base.stream().sorted(ORDER).toList();
        System.out.println("эталон: " + expected);

        for (int seed = 1; seed <= 5; seed++) {
            List<Course> shuffled = new ArrayList<>(base);
            Collections.shuffle(shuffled, new Random(seed));
            List<Course> sorted = shuffled.stream().sorted(ORDER).toList();
            System.out.println("порядок #" + seed + ": первый=" + shuffled.get(0).code()
                    + ", совпало с эталоном=" + sorted.equals(expected));
        }
        System.out.println("tie-breakers: level -> duration -> code, результат не зависит от исходного порядка");
    }

    record Course(String code, Level level, int duration) {
    }
}
