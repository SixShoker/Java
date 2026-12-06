package JavaW.Practice3;

import java.util.*;

public class Task8 {
    public static void main(String[] args) {
        System.out.println("Задача 8: Нарушение LSP");
        CourseRepository full = new InMemoryCourseRepository();
        ReadOnlyRepository ro = new ReadOnlyCourseRepo();
        full.save(new Course(1, "Java"));
        System.out.println(ro.find(1).map(Course::name).orElse("none"));
        try {
            new ReadOnlyCourseRepository().save(new Course(2, "X"));
        } catch (UnsupportedOperationException e) {
            System.out.println("RO.save выбросил UnsupportedOperationException (нарушение LSP)");
        }
        System.out.println("Исправление: разделить ReadOnlyRepository и WritableRepository.");
    }

    static class Course {
        final long id;
        final String name;
        Course(long id, String name) { this.id = id; this.name = name; }
        String name() { return name; }
    }

    interface CourseRepository {
        void save(Course c);
        Optional<Course> find(long id);
        List<Course> findAll();
    }

    interface ReadOnlyRepository {
        Optional<Course> find(long id);
        List<Course> findAll();
    }

    interface WritableRepository {
        void save(Course c);
    }

    static class InMemoryCourseRepository implements CourseRepository, ReadOnlyRepository, WritableRepository {
        private final Map<Long, Course> m = new HashMap<>();
        @Override
        public void save(Course c) { m.put(c.id, c); }
        @Override
        public Optional<Course> find(long id) { return Optional.ofNullable(m.get(id)); }
        @Override
        public List<Course> findAll() { return List.copyOf(m.values()); }
    }

    static class ReadOnlyCourseRepo implements ReadOnlyRepository {
        private final CourseRepository base = new InMemoryCourseRepository();
        ReadOnlyCourseRepo() { /* может содержать данные */ }
        @Override
        public Optional<Course> find(long id) { return Optional.ofNullable(new InMemoryCourseRepository().find(id).orElse(null)); }
        @Override
        public List<Course> findAll() { return List.of(); }
        // не реализует save -> не обещает операцию
    }

    // демонстрация старого нарушения
    static class ReadOnlyCourseRepository extends InMemoryCourseRepository {
        @Override
        public void save(Course c) {
            throw new UnsupportedOperationException("read-only");
        }
    }
}
