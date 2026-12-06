package JavaW.Practice8;

import java.util.IntSummaryStatistics;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Task6 {
    public static void main(String[] args) {
        var courses = IntStream.range(0, 1000)
                .mapToObj(i -> new Course("C" + i, i % 97))
                .toList();

        Stats custom = courses.parallelStream().collect(statsCollector());
        IntSummaryStatistics standard = courses.stream()
                .collect(Collectors.summarizingInt(Course::duration));

        System.out.println("custom: count=" + custom.count() + ", sum=" + custom.sum()
                + ", min=" + custom.min() + ", max=" + custom.max());
        System.out.println("standard: count=" + standard.getCount() + ", sum=" + standard.getSum()
                + ", min=" + standard.getMin() + ", max=" + standard.getMax());
        System.out.println("поля совпали: "
                + (custom.count() == standard.getCount()
                && custom.sum() == standard.getSum()
                && custom.min() == standard.getMin()
                && custom.max() == standard.getMax()));
        System.out.println("combiner реально используется в parallelStream и возвращает объединённый accumulator");
        System.out.println("finisher возвращает immutable Stats; mutable static state отсутствует");
    }

    static Collector<Course, ?, Stats> statsCollector() {
        return Collector.of(
                Accumulator::new,
                Accumulator::add,
                Accumulator::merge,
                Accumulator::finish);
    }

    static final class Accumulator {
        private long count;
        private long sum;
        private int min = Integer.MAX_VALUE;
        private int max = Integer.MIN_VALUE;

        void add(Course course) {
            int value = course.duration();
            count++;
            sum += value;
            min = Math.min(min, value);
            max = Math.max(max, value);
        }

        Accumulator merge(Accumulator other) {
            count += other.count;
            sum += other.sum;
            min = Math.min(min, other.min);
            max = Math.max(max, other.max);
            return this;
        }

        Stats finish() {
            if (count == 0) {
                return new Stats(0, 0, 0, 0);
            }
            return new Stats(count, sum, min, max);
        }
    }

    record Course(String code, int duration) {
    }

    record Stats(long count, long sum, int min, int max) {
    }
}
