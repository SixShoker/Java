package JavaW.Practice3;

public class Task5 {
    public static void main(String[] args) {
        System.out.println("Задача 5: Интерфейс или абстрактный класс");
        System.out.println("Identifiable -> interface (контракт идентификации)");
        System.out.println("CoursePolicy -> interface (поведение, разные стратегии)");
        System.out.println("BaseEntity -> abstract class (общая реализация полей+поведения)");
        System.out.println("Formatter<T> -> interface (контракт форматирования)");
        System.out.println("ClockProvider -> interface (inversion of control)");
        System.out.println("Мотив: интерфейс - поведение, абстрактный класс - общее состояние/шаблон.");
        System.out.println("Цена изменения: интерфейсы эволюционируют осторожнее (default), абстрактные классы жёстче по иерархии.");
    }

    interface Identifiable { long id(); }

    interface CoursePolicy { boolean allow(Object ctx); }

    static abstract class BaseEntity implements Identifiable {
        private final long id;
        BaseEntity(long id) { this.id = id; }
        public long id() { return id; }
    }

    interface Formatter<T> { String format(T t); }

    interface ClockProvider { long now(); }

    static class User extends BaseEntity { User(long id) { super(id); } }
}
