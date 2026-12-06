package JavaW.Practice3;

import java.util.*;

public class Task1 {
    public static void main(String[] args) {
        System.out.println("Задача 1: Один контракт, две реализации");
        CourseFormatter compact = new CompactCourseFormatter();
        CourseFormatter detailed = new DetailedCourseFormatter();
        Course c = new Course("Java", "ОПП");
        System.out.println(compact.format(c));
        System.out.println(detailed.format(c));
        System.out.println("Компилятор знает тип CourseFormatter, выбор метода происходит в runtime (dynamic dispatch).");
        System.out.println("Compile-time: CourseFormatter. Runtime: конкретный класс.");
    }

    static class Course {
        private final String name;
        private final String topic;
        Course(String name, String topic) {
            this.name = name;
            this.topic = topic;
        }
        String getName() { return name; }
        String getTopic() { return topic; }
    }

    interface CourseFormatter {
        String format(Course c);
    }

    static class CompactCourseFormatter implements CourseFormatter {
        @Override
        public String format(Course c) {
            return c.getName();
        }
    }

    static class DetailedCourseFormatter implements CourseFormatter {
        @Override
        public String format(Course c) {
            return c.getName() + " (" + c.getTopic() + ")";
        }
    }
}
