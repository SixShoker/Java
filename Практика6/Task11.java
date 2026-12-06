package JavaW.Practice6;

import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class Task11 {
    static final DateTimeFormatter OUT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm z");

    public static void main(String[] args) {
        Instant webinar = Instant.parse("2026-10-19T18:00:00Z");
        System.out.println("момент вебинара хранится как Instant: " + webinar);

        ZoneId[] zones = { ZoneId.of("UTC"), ZoneId.of("Europe/Moscow"), ZoneId.of("Asia/Tokyo"),
                ZoneId.of("America/New_York"), ZoneId.of("Asia/Novosibirsk") };
        for (ZoneId z : zones) {
            ZonedDateTime at = webinar.atZone(z);
            System.out.printf("%-17s %s  (дата для пользователя: %s)%n", z, at.format(OUT), at.toLocalDate());
        }

        ZoneId serverDefault = ZoneId.systemDefault();
        System.out.println("серверная default zone: " + serverDefault);
        System.out.println("форматирование через default: "
                + DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(serverDefault).format(webinar));
        System.out.println("форматирование с явной зоной организатора: "
                + DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.of("Europe/Moscow")).format(webinar));
        System.out.println("на другой машине default другая, и бизнес-дата сдвинется — поэтому её не берём неявно");

        try {
            System.out.println("формат Instant без зоны: "
                    + DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").format(webinar));
        } catch (DateTimeException e) {
            System.out.println("формат Instant без зоны -> поймано: " + e);
        }

        Instant deadline = webinar.minus(Duration.ofHours(24));
        System.out.println("дедлайн за 24 часа: " + deadline + " — Instant не зависит ни от какой зоны");
        System.out.println("дата дедлайна для пользователя: " + deadline.atZone(ZoneId.of("Asia/Tokyo")).toLocalDate());
        System.out.println("контракт: храним Instant, зону передаём явно в точке отображения");
        System.out.println("иначе результат зависит от default zone машины, а не от бизнес-правила");
    }
}
