package JavaW.Practice6;

import java.math.BigDecimal;

public class Task5 {
    public static void main(String[] args) {
        BigDecimal fromDouble = new BigDecimal(0.1);
        BigDecimal fromValue = BigDecimal.valueOf(0.1);
        BigDecimal fromString = new BigDecimal("0.1");

        System.out.println("new BigDecimal(0.1)      = " + fromDouble);
        System.out.println("BigDecimal.valueOf(0.1) = " + fromValue);
        System.out.println("new BigDecimal(\"0.1\")    = " + fromString);
        System.out.println("precision/scale: double=" + fromDouble.precision() + "/" + fromDouble.scale()
                + ", valueOf=" + fromValue.precision() + "/" + fromValue.scale()
                + ", string=" + fromString.precision() + "/" + fromString.scale());

        double d = 0.1 + 0.2;
        System.out.println("double: 0.1 + 0.2 = " + d + ", == 0.3 -> " + (d == 0.3));
        BigDecimal exact = fromString.add(new BigDecimal("0.2"));
        System.out.println("BigDecimal: 0.1 + 0.2 = " + exact + ", equals(0.3) -> " + exact.equals(new BigDecimal("0.3")));

        BigDecimal tail = fromValue.subtract(fromDouble);
        System.out.println("valueOf(0.1) - new BigDecimal(0.1) = " + tail + " — ненулевой хвост двоичной дроби");

        System.out.println("0.1 equals 0.10 -> " + fromValue.equals(new BigDecimal("0.10"))
                + ", compareTo -> " + fromValue.compareTo(new BigDecimal("0.10")) + " — значение то же, scale разный");

        String[] names = { "Java Core", "Java Pro", "SQL для аналитика" };
        BigDecimal[] prices = { new BigDecimal("1999.90"), new BigDecimal("899.50"), new BigDecimal("149.90") };
        double doubleTotal = 0;
        BigDecimal exactTotal = BigDecimal.ZERO;
        for (int i = 0; i < names.length; i++) {
            doubleTotal += prices[i].doubleValue();
            exactTotal = exactTotal.add(prices[i]);
            System.out.printf("%-18s %s (через double: %s)%n", names[i], prices[i], prices[i].doubleValue());
        }
        System.out.println("итог через double:     " + doubleTotal);
        System.out.println("итог через BigDecimal: " + exactTotal);
        System.out.println("сравнение по compareTo: " + (BigDecimal.valueOf(doubleTotal).compareTo(exactTotal) == 0));
        System.out.println("для денег берём строковый конструктор или valueOf: двоичный 0.1 превращается в «вечный» хвост");
    }
}
