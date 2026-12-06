package JavaW.Practice6;

public class Task2 {
    static final int LINES = 10_000;

    public static void main(String[] args) {
        String[] lines = new String[LINES];
        for (int i = 0; i < LINES; i++) {
            lines[i] = "строка отчёта №" + i + "; статус=OK; длительный текст для нагруженности конкатенации";
        }

        long bestPlus = Long.MAX_VALUE;
        String viaPlus = "";
        for (int round = 0; round < 3; round++) {
            long t1 = System.nanoTime();
            String report = "";
            for (String line : lines) report = report + line + "\n";
            long t2 = System.nanoTime();
            viaPlus = report;
            bestPlus = Math.min(bestPlus, t2 - t1);
        }

        long bestBuilder = Long.MAX_VALUE;
        String viaBuilder = "";
        for (int round = 0; round < 3; round++) {
            long t1 = System.nanoTime();
            StringBuilder sb = new StringBuilder(LINES * 76);
            for (String line : lines) sb.append(line).append('\n');
            long t2 = System.nanoTime();
            viaBuilder = sb.toString();
            bestBuilder = Math.min(bestBuilder, t2 - t1);
        }

        System.out.println("строк: " + LINES + ", отчёты совпадают: " + viaPlus.equals(viaBuilder));
        System.out.println("длина отчёта: " + viaBuilder.length() + " символов");
        System.out.printf("+ в цикле:     %d ms (лучший из 3 прогонов)%n", bestPlus / 1_000_000);
        System.out.printf("StringBuilder: %d ms (лучший из 3 прогонов)%n", bestBuilder / 1_000_000);
        System.out.println("эксперимент учебный, не JMH: без изоляции JIT и GC, смотрим только порядок величин");
        System.out.println("String неизменяем: report + line создаёт новый объект, старая строка становится мусором");
        System.out.println("StringBuilder изменяем и дописывает в один буфер, поэтому не растёт квадратично");

        String original = "Java";
        String reference = original;
        original += " Core";
        System.out.println("после original += \" Core\": original=" + original + ", reference=" + reference);
        System.out.println("изменилась только ссылка, объект строки прежний — так работает неизменяемость");
    }
}
