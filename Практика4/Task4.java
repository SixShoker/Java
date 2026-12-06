package JavaW.Practice4;

public class Task4 {
    public static void main(String[] args) {
        System.out.println("=== Задание 4: try-catch-finally. Поведение return/throw в finally ===");
        
        System.out.println("\n1) finally не перехватывает/не заменяет, но может выполниться до возврата");
        System.out.println("result1 = " + test1());
        
        System.out.println("\n2) finally с return ПЕРЕЗАПИСЫВАЕТ return из try");
        System.out.println("result2 = " + test2());
        
        System.out.println("\n3) finally с throw ПЕРЕЗАПИСЫВАЕТ throw из try");
        try {
            test3();
            System.out.println("НЕ должно выполниться");
        } catch (Exception e) {
            System.out.println("catch в main (из finally): " + e);
        }
        
        System.out.println("\n4) finally с throw ПЕРЕЗАПИСЫВАЕТ throw из catch");
        try {
            test4();
            System.out.println("НЕ должно выполниться");
        } catch (Exception e) {
            System.out.println("catch в main (из finally): " + e);
        }
    }

    private static String test1() {
        try {
            System.out.println("try: бросаем исключение");
            throw new RuntimeException("из try");
        } catch (RuntimeException e) {
            System.out.println("catch: поймано " + e);
            return "from catch";
        } finally {
            System.out.println("finally: выполняется всегда (даже при return/throw)");
        }
    }

    private static String test2() {
        try {
            System.out.println("try: возвращаем 'from try'");
            return "from try";
        } finally {
            System.out.println("finally: есть return 'from finally' -> перезаписывает!");
            return "from finally";
        }
    }

    private static String test3() {
        try {
            System.out.println("try: бросаем 'из try'");
            throw new RuntimeException("из try");
        } finally {
            System.out.println("finally: бросаем 'из finally' -> перезаписывает try-throw");
            throw new RuntimeException("из finally");
        }
    }

    private static String test4() {
        try {
            System.out.println("try: бросаем 'из try'");
            throw new RuntimeException("из try");
        } catch (RuntimeException e) {
            System.out.println("catch: поймано, бросаем 'из catch'");
            throw new RuntimeException("из catch");
        } finally {
            System.out.println("finally: бросаем 'из finally' -> перезаписывает catch-throw");
            throw new RuntimeException("из finally");
        }
    }
}
