package JavaW.Practice6;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.MonthDay;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.zone.ZoneOffsetTransition;
import java.util.ArrayList;
import java.util.List;

public class Task15 {
    static final DateTimeFormatter OUT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm z");

    public static void main(String[] args) {
        ZoneId organizer = ZoneId.of("America/New_York");
        Money price = Money.of("12000.00", "RUB");
        Instant earlyBirdUntil = Instant.parse("2026-03-01T00:00:00Z");

        System.out.println("=== CourseHub: вебинар «Продвинутая Java», 4 занятия ===");
        System.out.println("организатор: " + organizer + ", цена: " + price
                + ", early-bird до " + earlyBirdUntil + " (граница включительно)");

        System.out.println("--- защита выбора типов ---");
        System.out.println("Instant       — момент эфира, одно значение для всех зон");
        System.out.println("ZonedDateTime — отображение и DST-правила точки показа");
        System.out.println("LocalDate     — календарь занятий, weekday и leap-day");
        System.out.println("Period P1W    — недельный шаг занятий (календарный)");
        System.out.println("Duration PT2H — длительность эфира и таймаут (физическое время)");
        System.out.println("BigDecimal    — деньги без двоичных артефактов");

        System.out.println("--- DST: план 02:30 не существует ---");
        LocalDateTime planned = LocalDateTime.of(2026, 3, 8, 2, 30);
        ZoneOffsetTransition tr = organizer.getRules().getTransition(planned);
        System.out.println("переход: " + tr + ", длина " + tr.getDuration());
        try {
            System.out.println("ofStrict: " + ZonedDateTime.ofStrict(planned, ZoneOffset.ofHours(-5), organizer));
        } catch (DateTimeException e) {
            System.out.println("ofStrict -> поймано: " + e.getMessage());
        }
        ZonedDateTime lesson = resolveGap(planned, organizer);
        System.out.println("политика: сдвигаем вперёд на длину перехода -> " + lesson.format(OUT));
        Instant firstSession = lesson.toInstant();
        System.out.println("хранимый момент: " + firstSession);

        System.out.println("--- отображение в трёх зонах ---");
        for (ZoneId z : List.of(ZoneId.of("UTC"), ZoneId.of("Europe/Moscow"), ZoneId.of("Asia/Tokyo"))) {
            System.out.printf("%-15s %s%n", z, firstSession.atZone(z).format(OUT));
        }
        System.out.println("default zone сервера (" + ZoneId.systemDefault() + ") в расчёт не берём");

        System.out.println("--- граница early-bird ---");
        List<Instant> orders = List.of(Instant.parse("2026-02-28T23:59:59Z"), earlyBirdUntil,
                Instant.parse("2026-03-01T00:00:01Z"));
        for (Instant order : orders) {
            boolean early = !order.isAfter(earlyBirdUntil);
            Money due = early ? price.percentage(new BigDecimal("90")) : price;
            System.out.println(order + " -> early-bird=" + early + ", к оплате " + due);
        }

        System.out.println("--- занятия: leap day и Period ---");
        LocalDate first = LocalDate.of(2028, 2, 29);
        List<LocalDate> sessions = new ArrayList<>();
        LocalDate day = first;
        for (int i = 0; i < 4; i++) {
            sessions.add(day);
            day = day.plus(Period.ofWeeks(1));
        }
        System.out.println("шаг P1W от 29.02.2028: " + sessions);
        try {
            LocalDate.of(2027, 2, 29);
        } catch (DateTimeException e) {
            System.out.println("29.02.2027 -> поймано: " + e.getMessage());
        }
        System.out.println("MonthDay 29.02 валиден в 2028: " + MonthDay.of(2, 29).isValidYear(2028)
                + ", в 2027: " + MonthDay.of(2, 29).isValidYear(2027));
        System.out.println("интервал первых двух занятий: "
                + Duration.between(first.atStartOfDay(), sessions.get(1).atStartOfDay()));

        System.out.println("--- возврат пропорционально оставшимся занятиям ---");
        RefundService refunds = new RefundService("RUB", RoundingMode.HALF_EVEN);
        for (int attended : new int[] { 1, 4, 0 }) {
            System.out.println("посещено " + attended + " из 4 -> возврат " + refunds.refund(price, attended, 4));
        }
        System.out.println("100.00 за 3 занятия, посещено 1 -> возврат "
                + refunds.refund(Money.of("100.00", "RUB"), 1, 3) + " (HALF_EVEN)");
        try {
            refunds.refund(Money.of("199.00", "USD"), 1, 4);
        } catch (IllegalStateException e) {
            System.out.println("возврат в USD при заказе в RUB -> поймано: " + e.getMessage());
        }
    }

    static ZonedDateTime resolveGap(LocalDateTime planned, ZoneId zone) {
        ZoneOffsetTransition tr = zone.getRules().getTransition(planned);
        if (tr != null && tr.isGap()) return planned.plus(tr.getDuration()).atZone(zone);
        return planned.atZone(zone);
    }

    static final class RefundService {
        private final String orderCurrency;
        private final RoundingMode mode;

        RefundService(String orderCurrency, RoundingMode mode) {
            this.orderCurrency = orderCurrency;
            this.mode = mode;
        }

        Money refund(Money paid, int attended, int total) {
            if (!paid.currency.equals(orderCurrency)) {
                throw new IllegalStateException("возврат в " + paid.currency + " при оплате в " + orderCurrency);
            }
            if (attended < 0 || attended > total) {
                throw new IllegalArgumentException("посещения вне диапазона: " + attended + " из " + total);
            }
            int remaining = total - attended;
            BigDecimal value = paid.amount.multiply(BigDecimal.valueOf(remaining))
                    .divide(BigDecimal.valueOf(total), 2, mode);
            return Money.of(value, orderCurrency);
        }
    }

    static final class Money {
        final BigDecimal amount;
        final String currency;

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
            return new Money(amount.setScale(2, RoundingMode.HALF_EVEN), currency);
        }

        Money percentage(BigDecimal percent) {
            return of(amount.multiply(percent).divide(new BigDecimal("100"), MathContext.DECIMAL64), currency);
        }

        @Override
        public String toString() {
            return amount + " " + currency;
        }
    }
}
