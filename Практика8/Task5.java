package JavaW.Practice8;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class Task5 {
    public static void main(String[] args) {
        List<Course> courses = List.of(
                new Course("CS101", 40),
                new Course("CS201", 80),
                new Course("CS301", 80),
                new Course("CS102", 30));

        Comparator<Course> byLength = Comparator
                .comparingInt(Course::duration)
                .thenComparing(Course::code);

        Optional<Course> longest = courses.stream().max(byLength);
        String description = longest
                .map(course -> course.code() + " / " + course.duration() + " ч")
                .orElse("каталог пуст");
        Optional<String> upperCode = longest.map(course -> course.code().toUpperCase(Locale.ROOT));

        System.out.println("самый длинный курс: " + description);
        System.out.println("преобразованный результат: " + upperCode.orElse("нет данных"));
        System.out.println("tie-breakers: duration, затем code; Optional.get не используется");

        Optional<Course> empty = List.<Course>of().stream().max(byLength);
        String fallback = empty
                .map(course -> course.code())
                .orElse("fallback: каталог пуст");
        System.out.println("пустой каталог: " + fallback);
        System.out.println("Optional не хранится в поле сущности, а возвращается как результат вычисления");
    }

    record Course(String code, int duration) {
    }
}
