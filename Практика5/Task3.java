package JavaW.Practice5;

import java.util.*;

record Course(String id, String title) {}

public class Task3 {
    public static void main(String[] args) {
        List<Course> input = List.of(
                new Course("CS101", "OOP"),
                new Course("CS101", "Algo"),
                new Course("MA101", "Math")
        );

        System.out.println("вход: " + input);
        System.out.println("--- без обработки дублей (молчаливая перезапись) ---");

        Map<String, Course> silent = new HashMap<>();
        for (Course c : input) silent.put(c.id(), c);
        System.out.println("результат: " + silent);

        System.out.println("--- с явной обработкой дублей ---");

        Map<String, Course> index = new HashMap<>();
        try {
            for (Course c : input) {
                index.merge(c.id(), c, (oldV, newV) -> {
                    throw new IllegalStateException("Duplicate id: " + newV.id());
                });
            }
        } catch (IllegalStateException e) {
            System.out.println("поймано: " + e.getMessage());
            System.out.println("индекс на момент ошибки: " + index);
        }

        System.out.println("--- исправленный вход (уникальные id) ---");

        List<Course> fixed = List.of(
                new Course("CS101", "OOP"),
                new Course("CS102", "Algo"),
                new Course("MA101", "Math")
        );
        Map<String, Course> ok = new HashMap<>();
        for (Course c : fixed) {
            ok.merge(c.id(), c, (oldV, newV) -> {
                throw new IllegalStateException("Duplicate id: " + newV.id());
            });
        }
        System.out.println("результат: " + ok);
    }
}
