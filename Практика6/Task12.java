package JavaW.Practice6;

import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.zone.ZoneOffsetTransition;

public class Task12 {
    public static void main(String[] args) {
        ZoneId ny = ZoneId.of("America/New_York");
        LocalDateTime gap = LocalDateTime.of(2026, 3, 8, 2, 30);

        System.out.println("зона " + ny + ": локальные 02:30 в день перехода EST->EDT не существует");
        System.out.println("действительные смещения: " + ny.getRules().getValidOffsets(gap));
        try {
            System.out.println("ofStrict: " + ZonedDateTime.ofStrict(gap, ZoneOffset.ofHours(-5), ny));
        } catch (DateTimeException e) {
            System.out.println("ofStrict -> поймано: " + e.getMessage());
        }
        System.out.println("lenient (atZone) молча двигает вперёд: " + gap.atZone(ny));

        ZoneOffsetTransition tr = ny.getRules().getTransition(gap);
        System.out.println("переход: " + tr + ", длина " + tr.getDuration());
        System.out.println("политика для несуществующего занятия: сдвиг на длину перехода -> " + resolve(gap, ny));

        LocalDateTime overlap = LocalDateTime.of(2026, 11, 1, 1, 30);
        ZonedDateTime first = overlap.atZone(ny);
        ZonedDateTime second = first.withLaterOffsetAtOverlap();
        System.out.println("2026-11-01 01:30 встречается дважды: " + first + " и " + second);
        System.out.println("между повторами: " + Duration.between(first, second));

        ZonedDateTime before = LocalDateTime.of(2026, 3, 8, 1, 30).atZone(ny);
        System.out.println("01:30 + 1 час  = " + before.plusHours(1));
        ZonedDateTime noon = LocalDateTime.of(2026, 3, 7, 12, 0).atZone(ny);
        System.out.println("07.03 12:00 + 1 день  = " + noon.plusDays(1));
        System.out.println("07.03 12:00 + 24 часа = " + noon.plusHours(24));
        System.out.println("длительность суток после перехода: "
                + Duration.between(noon.plusDays(1).toInstant(), noon.plusHours(24).toInstant()));
        System.out.println("в расписании используем plusDays (стабильное локальное время), таймеры — через plus(Duration)");
    }

    static ZonedDateTime resolve(LocalDateTime planned, ZoneId zone) {
        ZoneOffsetTransition tr = zone.getRules().getTransition(planned);
        if (tr != null && tr.isGap()) return planned.plus(tr.getDuration()).atZone(zone);
        return planned.atZone(zone);
    }
}
