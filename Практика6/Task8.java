package JavaW.Practice6;

import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.Year;
import java.time.format.DateTimeFormatter;

public class Task8 {
    static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static void main(String[] args) {
        LocalDate courseStart = LocalDate.of(2026, 9, 1);
        System.out.println("старт курса: " + fmt(courseStart) + " (" + courseStart.getDayOfWeek() + ")");

        for (int module = 1; module <= 4; module++) {
            LocalDate moduleStart = courseStart.plusWeeks((module - 1) * 3L);
            System.out.println("модуль " + module + " стартует " + fmt(moduleStart) + " (" + moduleStart.getDayOfWeek() + ")");
        }

        LocalDate courseEnd = courseStart.plusWeeks(12).minusDays(1);
        System.out.println("последний календарный день: " + fmt(courseEnd) + " (" + courseEnd.getDayOfWeek() + ")");
        LocalDate lastStudy = courseEnd;
        while (lastStudy.getDayOfWeek() == DayOfWeek.SATURDAY || lastStudy.getDayOfWeek() == DayOfWeek.SUNDAY) {
            lastStudy = lastStudy.minusDays(1);
        }
        System.out.println("последний учебный день (без выходных): " + fmt(lastStudy) + " (" + lastStudy.getDayOfWeek() + ")");

        LocalDate untouched = courseStart;
        LocalDate shifted = courseStart.plusWeeks(12);
        System.out.println("неизменяемость: start=" + fmt(untouched)
                + " после plusWeeks не изменился, результат=" + fmt(shifted));

        System.out.println("2024 високосный: " + Year.isLeap(2024) + ", 2026 високосный: " + Year.isLeap(2026));
        System.out.println("MonthDay 29.02 валиден в 2028: " + MonthDay.of(2, 29).isValidYear(2028)
                + ", в 2026: " + MonthDay.of(2, 29).isValidYear(2026));
        try {
            LocalDate.of(2026, 2, 29);
        } catch (DateTimeException e) {
            System.out.println("LocalDate.of(2026, 02, 29) -> поймано: " + e.getMessage());
        }

        LocalDate leapStart = LocalDate.of(2028, 2, 29);
        System.out.println("вебинар в leap-day " + fmt(leapStart)
                + ", через неделю: " + fmt(leapStart.plusWeeks(1))
                + ", через год: " + fmt(leapStart.plusYears(1)) + " (клампинг на конец месяца)");
    }

    static String fmt(LocalDate d) {
        return d.format(DF);
    }
}
