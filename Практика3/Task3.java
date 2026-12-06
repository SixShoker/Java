package JavaW.Practice3;

public class Task3 {
    public static void main(String[] args) {
        System.out.println("Задача 3: Полиморфный массив");
        CourseFormatter[] arr = new CourseFormatter[3];
        arr[0] = new CompactCourseFormatter();
        arr[1] = new DetailedCourseFormatter();
        arr[2] = new ShortCourseFormatter();
        Course c = new Course("Java", "OOP");
        for (CourseFormatter f : arr) {
            System.out.println(f.format(c));
        }
        System.out.println("Клиент зависит только от интерфейса CourseFormatter.");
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
        public String format(Course c) { return c.getName(); }
    }

    static class DetailedCourseFormatter implements CourseFormatter {
        @Override
        public String format(Course c) { return c.getName() + " (" + c.getTopic() + ")"; }
    }

    static class ShortCourseFormatter implements CourseFormatter {
        @Override
        public String format(Course c) { return c.getName().substring(0, Math.min(3, c.getName().length())); }
    }
}
