package JavaW.Practice3;

public class Task6 {
    public static void main(String[] args) {
        System.out.println("Задача 6: Переопределение без случайной перегрузки");
        Parent p = new Child();
        p.m1("x");
        p.m2(1);
        System.out.println("--- правильные варианты через локальные классы ---");
        class P {
            void m1(String s) { System.out.println("P.m1(s)"); }
            void m2(int x) { System.out.println("P.m2(int)"); }
            Number m3() { System.out.println("P.m3"); return 1; }
            void m4(String s) { System.out.println("P.m4"); }
        }
        class C extends P {
            @Override
            void m1(String s) { System.out.println("C.m1(s)"); }
            @Override
            void m2(int x) { System.out.println("C.m2(int)"); }
            @Override
            Integer m3() { System.out.println("C.m3"); return 2; }
            @Override
            void m4(String s) { System.out.println("C.m4"); }
        }
        P pc = new C();
        pc.m1("y");
        pc.m2(2);
        System.out.println(pc.m3());
        pc.m4("z");
        System.out.println("--- объяснение ошибок (без компиляции неправильных вариантов) ---");
        System.out.println("Без @Override: изменение сигнатуры (параметр) -> перегрузка, а не override.");
        System.out.println("Сужение доступа: private/protected конфликт.");
        System.out.println("Возврат нековариантный: String вместо Number -> ошибка.");
        System.out.println("final-метод нельзя override.");
    }

    static class Parent {
        void m1(String s) { System.out.println("Parent.m1"); }
        void m2(int x) { System.out.println("Parent.m2"); }
    }
    static class Child extends Parent {
        @Override
        void m1(String s) { System.out.println("Child.m1"); }
        @Override
        void m2(int x) { System.out.println("Child.m2"); }
    }
}
