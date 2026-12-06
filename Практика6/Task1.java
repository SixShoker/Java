package JavaW.Practice6;

public class Task1 {
    public static void main(String[] args) {
        String lit = "JAVA";
        String sameLit = "JAVA";
        String created = new String("JAVA");
        String compileTime = "JAV" + "A";
        String prefix = "JAV";
        String suffix = "A";
        String runtime1 = prefix + suffix;
        String runtime2 = prefix + suffix;
        String upper = "java".toUpperCase();

        check("литерал vs литерал", lit, lit, true, true);
        check("два литерала с одинаковым текстом", lit, sameLit, true, true);
        check("литерал vs new String", lit, created, false, true);
        check("new String vs new String", created, new String("JAVA"), false, true);
        check("compile-time конкатенация vs литерал", lit, compileTime, true, true);
        check("runtime-конкатенация vs литерал", lit, runtime1, false, true);
        check("две runtime-конкатенации", runtime1, runtime2, false, true);
        check("runtime.intern() vs литерал", lit, runtime1.intern(), true, true);
        check("runtime2.intern() vs runtime1.intern()", runtime2.intern(), runtime1.intern(), true, true);
        check("toUpperCase vs литерал", lit, upper, false, true);
        check("StringBuilder.toString() vs литерал", new StringBuilder("JAVA").toString(), lit, false, true);
        check("литерал vs другой текст", lit, "PYTHON", false, false);

        System.out.println("правило: текст сравниваем через equals/compareTo — это сравнение содержимого");
        System.out.println("== проверяет только ссылки и годится лишь для вопроса «тот ли это самый объект»");
        System.out.println("intern() возвращает представление из pool, полагаться на него в бизнес-коде нельзя");
        System.out.println("литералы компилируются в constant pool и переиспользуются, new String всегда новый объект");
    }

    static void check(String label, String a, String b, boolean predictSame, boolean predictEquals) {
        boolean same = a == b;
        boolean equals = a.equals(b);
        System.out.printf("%-36s == предсказание=%-5s факт=%-5s | equals предсказание=%-5s факт=%s%n",
                label, predictSame, same, predictEquals, equals);
    }
}
