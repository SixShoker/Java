package JavaW.Practice6;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

public class Task9 {
    public static void main(String[] args) {
        ZoneId ny = ZoneId.of("America/New_York");
        ZonedDateTime start = ZonedDateTime.of(LocalDate.of(2026, 3, 7), LocalTime.of(12, 0), ny);

        ZonedDateTime plusPeriod = start.plus(Period.ofDays(1));
        ZonedDateTime plusDuration = start.plus(Duration.ofHours(24));
        System.out.println("старт:                   " + start);
        System.out.println("+ Period.ofDays(1):      " + plusPeriod + "  прошло " + Duration.between(start, plusPeriod));
        System.out.println("+ Duration.ofHours(24):  " + plusDuration + "  прошло " + Duration.between(start, plusDuration));
        System.out.println("разница результатов: " + Duration.between(plusPeriod.toInstant(), plusDuration.toInstant()));
        System.out.println("за счёт перехода EST->EDT следующие сутки длились 23 часа");

        LocalDate d1 = LocalDate.of(2026, 1, 31);
        System.out.println("31.01 + Period.ofMonths(1) = " + d1.plus(Period.ofMonths(1)) + " (клампинг на конец февраля)");
        System.out.println("31.01 + 30 дней            = " + d1.plusDays(30));
        System.out.println("Period.between(31.01, 01.03) = " + Period.between(d1, LocalDate.of(2026, 3, 1)));
        System.out.println("ChronoUnit.DAYS между теми же датами = " + ChronoUnit.DAYS.between(d1, LocalDate.of(2026, 3, 1)));

        System.out.println("без зоны разницы нет: "
                + start.toLocalDateTime().plusDays(1) + " vs " + start.toLocalDateTime().plusHours(24));
        System.out.println("инстанты: +1 день = " + plusPeriod.toInstant() + ", +24 часа = " + plusDuration.toInstant());
        System.out.println("разница ровно на длину перехода: "
                + Duration.between(plusPeriod.toInstant(), plusDuration.toInstant()));

        System.out.println("срок подписки -> Period (календарь, «один месяц» с 31.01 наступит 28.02)");
        System.out.println("timeout подключения -> Duration (физические секунды, 30с не зависят от календаря)");
        System.out.println("Period=" + Period.ofMonths(1) + ", Duration=" + Duration.ofSeconds(30));
    }
}
