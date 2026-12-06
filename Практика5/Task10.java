package JavaW.Practice5;

import java.util.*;

public class Task10 {
    public static void main(String[] args) {
        System.out.println("--- Course: title не в equals/hashCode ---");
        Set<Course> set = new HashSet<>();
        Course c = new Course("CS101", "OOP");
        set.add(c);
        System.out.println("до изменения: " + set.contains(c));
        c.title = "OOP v2";
        System.out.println("после изменения title: " + set.contains(c));

        System.out.println("--- BadCourse: title в hashCode ---");
        Set<BadCourse> bad = new HashSet<>();
        BadCourse b = new BadCourse("CS101", "OOP");
        bad.add(b);
        System.out.println("до изменения: " + bad.contains(b));
        b.title = "OOP v2";
        System.out.println("после изменения title: " + bad.contains(b));
        System.out.println("размер set: " + bad.size());
        System.out.println("элементы: " + bad);
    }

    static final class Course {
        final String id;
        String title;

        Course(String id, String title) {
            this.id = id;
            this.title = title;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Course c && id.equals(c.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        @Override
        public String toString() {
            return "Course(" + id + ", " + title + ")";
        }
    }

    static final class BadCourse {
        final String id;
        String title;

        BadCourse(String id, String title) {
            this.id = id;
            this.title = title;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof BadCourse b && id.equals(b.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, title);
        }

        @Override
        public String toString() {
            return "BadCourse(" + id + ", " + title + ")";
        }
    }
}