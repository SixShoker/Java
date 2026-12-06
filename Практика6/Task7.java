package JavaW.Practice6;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;

public class Task7 {
    static final String ALGORITHM = "L64X128MixRandom";

    public static void main(String[] args) {
        RandomGenerator test1 = RandomGeneratorFactory.of(ALGORITHM).create(42);
        RandomGenerator test2 = RandomGeneratorFactory.of(ALGORITHM).create(42);
        List<Long> run1 = sample(test1, 5);
        List<Long> run2 = sample(test2, 5);
        System.out.println("seed=42, прогон 1: " + run1);
        System.out.println("seed=42, прогон 2: " + run2);
        System.out.println("детерминизм на двух запусках: " + run1.equals(run2));

        RandomGenerator production = RandomGeneratorFactory.of(ALGORITHM).create();
        System.out.println("production (без seed): " + sample(production, 5));

        RandomGenerator gen = RandomGeneratorFactory.of(ALGORITHM).create(2026);
        int n = 1000;
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        double sum = 0;
        for (int i = 0; i < n; i++) {
            int grade = gen.nextInt(60, 101);
            min = Math.min(min, grade);
            max = Math.max(max, grade);
            sum += grade;
        }
        double mean = sum / n;
        System.out.println("выборка n=" + n + ", значения из диапазона [60, 101)");
        System.out.println("границы выборки: [" + min + ", " + max + "]");
        System.out.println("среднее: " + mean);
        System.out.println("Math.round/rint: " + Math.round(mean) + " / " + Math.rint(mean));
        System.out.println("среднее до 2 знаков HALF_EVEN: " + BigDecimal.valueOf(mean).setScale(2, RoundingMode.HALF_EVEN));

        List<String> algorithms = new ArrayList<>();
        RandomGeneratorFactory.all().limit(6).forEach(f -> algorithms.add(f.name()));
        System.out.println("алгоритмы из RandomGeneratorFactory: " + algorithms);
        System.out.println("тестовый источник всегда со seed, production — create() со случайным стартом");
    }

    static List<Long> sample(RandomGenerator gen, int count) {
        List<Long> values = new ArrayList<>();
        for (int i = 0; i < count; i++) values.add(gen.nextLong());
        return values;
    }
}
