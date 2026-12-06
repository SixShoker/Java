package JavaW.Practice8;

import java.util.List;
import java.util.stream.IntStream;

public class Task3 {
    public static void main(String[] args) {
        List<Minutes> parts = List.of(
                new Minutes(40), new Minutes(60), new Minutes(25),
                new Minutes(15), new Minutes(80));

        Minutes total = parts.stream().reduce(Minutes.ZERO, Minutes::plus);
        System.out.println("сумма duration: " + total.value() + " мин");

        Minutes wrong = parts.stream().reduce(new Minutes(30), Minutes::plus);
        System.out.println("неверная identity 30 мин: " + wrong.value()
                + " мин — результат сдвинут на identity");

        int sequential = IntStream.rangeClosed(1, 1000).reduce(0, (a, b) -> a - b);
        int parallel = IntStream.rangeClosed(1, 1000).parallel().reduce(0, (a, b) -> a - b);
        System.out.println("ассоциативный accumulator plus: 40+60+25+15+80 = "
                + parts.stream().reduce(Minutes.ZERO, Minutes::plus).value());
        System.out.println("неассоциативный accumulator minus: sequential=" + sequential
                + ", parallel=" + parallel + ", совпало=" + (sequential == parallel));
        System.out.println("identity должна быть нейтральной: ZERO + x = x; accumulator обязан быть ассоциативным");
    }

    record Minutes(long value) {
        static final Minutes ZERO = new Minutes(0);

        Minutes plus(Minutes other) {
            return new Minutes(value + other.value);
        }
    }
}
