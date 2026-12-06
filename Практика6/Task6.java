package JavaW.Practice6;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class Task6 {
    static final BigDecimal HUNDRED = new BigDecimal("100");
    static final BigDecimal CENT = new BigDecimal("0.01");

    public static void main(String[] args) {
        List<BigDecimal> amounts = List.of(new BigDecimal("999.99"), new BigDecimal("499.50"), new BigDecimal("120.05"));
        BigDecimal percent = new BigDecimal("15");

        for (RoundingMode mode : List.of(RoundingMode.HALF_UP, RoundingMode.HALF_EVEN)) {
            System.out.println("=== режим округления передан явно: " + mode + " ===");
            List<BigDecimal> parts = new ArrayList<>();
            for (BigDecimal a : amounts) parts.add(discountOf(a, percent, mode));

            BigDecimal expected = sum(amounts).multiply(percent).divide(HUNDRED).setScale(2, mode);
            BigDecimal rawSum = sum(parts);
            System.out.println("скидка по позициям:      " + parts + ", сумма=" + rawSum);
            System.out.println("ожидаемая сумма скидки:  " + expected);

            BigDecimal diff = expected.subtract(rawSum);
            if (diff.signum() != 0) {
                System.out.println("остаток " + diff + " копеек распределяем детерминированно: по кругу с первой позиции");
                applyRemainder(parts, diff);
            }
            System.out.println("итог: " + parts + ", сумма=" + sum(parts)
                    + ", совпадает с ожидаемым: " + sum(parts).equals(expected));
        }

        System.out.println("=== 10% от 0.25 на границе ===");
        System.out.println("HALF_UP:   " + discountOf(new BigDecimal("0.25"), new BigDecimal("10"), RoundingMode.HALF_UP));
        System.out.println("HALF_EVEN: " + discountOf(new BigDecimal("0.25"), new BigDecimal("10"), RoundingMode.HALF_EVEN));

        System.out.println("=== сломанный вызов ===");
        try {
            new BigDecimal("10.005").setScale(2);
        } catch (ArithmeticException e) {
            System.out.println("setScale(2) без режима -> ArithmeticException: " + e.getMessage());
        }
    }

    static BigDecimal discountOf(BigDecimal amount, BigDecimal percent, RoundingMode mode) {
        return amount.multiply(percent).divide(HUNDRED).setScale(2, mode);
    }

    static BigDecimal sum(List<BigDecimal> values) {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal v : values) total = total.add(v);
        return total;
    }

    static void applyRemainder(List<BigDecimal> parts, BigDecimal diff) {
        BigDecimal step = CENT.multiply(BigDecimal.valueOf(Integer.signum(diff.signum())));
        BigDecimal remaining = diff;
        for (int i = 0; remaining.signum() != 0; i++) {
            int idx = i % parts.size();
            parts.set(idx, parts.get(idx).add(step));
            remaining = remaining.subtract(step);
        }
    }
}
