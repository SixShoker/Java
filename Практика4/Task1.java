package JavaW.Practice4;

public class Task1 {
    public static void main(String[] args) {
        System.out.println("=== Задание 1: Цепочка методов с исключением и stack trace ===");
        try {
            methodA();
        } catch (RuntimeException e) {
            System.out.println("Тип исключения: " + e.getClass().getName());
            System.out.println("Сообщение: " + e.getMessage());
            System.out.println("Stack trace:");
            e.printStackTrace(System.out);
            System.out.println("--- Причина (cause): ---");
            if (e.getCause() != null) {
                System.out.println("cause тип: " + e.getCause().getClass().getName());
                System.out.println("cause сообщение: " + e.getCause().getMessage());
                e.getCause().printStackTrace(System.out);
            }
        }

        System.out.println("\n=== Исправленный вариант (исправляем причину, а не последнюю строку) ===");
        try {
            fixedMethodA();
        } catch (RuntimeException e) {
            System.out.println("catch в main: " + e);
        }
    }

    private static void methodA() {
        methodB();
    }

    private static void methodB() {
        methodC();
    }

    private static void methodC() {
        methodD();
    }

    private static void methodD() {
        // Бросаем исключение, сохраняя реальную причину в stack trace
        IllegalArgumentException cause = new IllegalArgumentException("Некорректный аргумент: id = -1");
        throw new RuntimeException("Ошибка при выполнении methodD", cause);
    }

    private static void fixedMethodA() {
        fixedMethodB();
    }

    private static void fixedMethodB() {
        fixedMethodC();
    }

    private static void fixedMethodC() {
        fixedMethodD();
    }

    private static void fixedMethodD() {
        // Исправляем причину (не передаём некорректные данные)
        System.out.println("fixedMethodD: всё корректно, исключение не бросаем");
    }
}
