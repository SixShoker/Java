package JavaW.Practice3;

public class Task10 {
    public static void main(String[] args) {
        System.out.println("Задача 10: Конфликт default-методов");
        Two t = new Two();
        t.log();
        System.out.println("Без явного override в классе, реализующем оба интерфейса с одинаковым default-методом, была бы ошибка компиляции.");
    }

    interface A {
        default void log() {
            System.out.println("A.log");
        }
    }

    interface B {
        default void log() {
            System.out.println("B.log");
        }
    }

    static class Two implements A, B {
        @Override
        public void log() {
            A.super.log();
        }
    }
}
