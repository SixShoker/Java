package JavaW.Practice6;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Task14 {
    public static void main(String[] args) {
        Money price = Money.of("12000.00", "RUB");
        Money fee = Money.of("350.505", "RUB");
        System.out.println("цена: " + price + ", комиссия 350.505 -> " + fee + " (HALF_EVEN до копеек)");
        System.out.println("add: " + price.add(fee) + ", subtract: " + price.subtract(fee));
        System.out.println("early-bird -15%: " + price.subtract(price.percentage(new BigDecimal("15"))));
        try {
            price.add(Money.of("100.00", "USD"));
        } catch (IllegalStateException e) {
            System.out.println("RUB + USD -> поймано: " + e.getMessage());
        }
        try {
            Money.of("1.00", "  ");
        } catch (IllegalArgumentException e) {
            System.out.println("пустая валюта -> поймано: " + e.getMessage());
        }
        try {
            price.add(null);
        } catch (NullPointerException e) {
            System.out.println("add(null) -> поймано: " + e.getMessage());
        }
        List<Money> thirds = Money.of("100.00", "RUB").allocation(3);
        System.out.println("allocation(3) от 100.00: " + thirds + ", сумма=" + sum(thirds));
        List<Money> sevens = Money.of("10.00", "RUB").allocation(7);
        System.out.println("allocation(7) от 10.00:  " + sevens + ", сумма=" + sum(sevens));

        Money m1 = Money.of("10.50", "RUB");
        Money m2 = Money.of("10.50", "RUB");
        System.out.println("equals " + m1 + " и " + m2 + ": " + m1.equals(m2)
                + ", hashCode равны: " + (m1.hashCode() == m2.hashCode()));
        System.out.println("разные валюты equals: " + m1.equals(Money.of("10.50", "USD")));
        System.out.println("BigDecimal 0.1 equals 0.10: " + new BigDecimal("0.1").equals(new BigDecimal("0.10"))
                + ", compareTo: " + new BigDecimal("0.1").compareTo(new BigDecimal("0.10"))
                + " — поэтому равенство денег: валюта + compareTo");
    }

    static BigDecimal sum(List<Money> values) {
        BigDecimal total = BigDecimal.ZERO;
        for (Money m : values) total = total.add(m.amount());
        return total;
    }
}

final class Money {
    static final int SCALE = 2;
    static final RoundingMode MODE = RoundingMode.HALF_EVEN;
    static final BigDecimal CENT = new BigDecimal("0.01");

    private final BigDecimal amount;
    private final String currency;

    private Money(BigDecimal amount, String currency) {
        this.amount = amount;
        this.currency = currency;
    }

    static Money of(String amount, String currency) {
        return of(new BigDecimal(amount), currency);
    }

    static Money of(BigDecimal amount, String currency) {
        if (amount == null || currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("amount и currency обязательны: " + amount + "/" + currency);
        }
        return new Money(amount.setScale(SCALE, MODE), currency);
    }

    Money add(Money other) {
        checkSameCurrency(other);
        return of(amount.add(other.amount), currency);
    }

    Money subtract(Money other) {
        checkSameCurrency(other);
        return of(amount.subtract(other.amount), currency);
    }

    Money percentage(BigDecimal percent) {
        if (percent == null) throw new NullPointerException("percent == null");
        return of(amount.multiply(percent).divide(new BigDecimal("100"), MathContext.DECIMAL64), currency);
    }

    List<Money> allocation(int parts) {
        if (parts <= 0) throw new IllegalArgumentException("parts должен быть > 0, получено " + parts);
        BigDecimal base = amount.divide(BigDecimal.valueOf(parts), SCALE, RoundingMode.DOWN);
        BigDecimal rest = amount.subtract(base.multiply(BigDecimal.valueOf(parts)));
        int extraCents = rest.movePointRight(SCALE).intValueExact();
        List<Money> out = new ArrayList<>(parts);
        for (int i = 0; i < parts; i++) {
            out.add(new Money(i < extraCents ? base.add(CENT) : base, currency));
        }
        return out;
    }

    BigDecimal amount() {
        return amount;
    }

    private void checkSameCurrency(Money other) {
        if (other == null) throw new NullPointerException("other == null");
        if (!currency.equals(other.currency)) {
            throw new IllegalStateException("смешение валют: " + currency + " и " + other.currency);
        }
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Money m && currency.equals(m.currency) && amount.compareTo(m.amount) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(currency, amount.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return amount + " " + currency;
    }
}
