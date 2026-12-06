package JavaW.Practice5;

import java.util.*;

public class Task5 {
    public static void main(String[] args) {
        List<String> list = new ArrayList<>(List.of("A", "B", "C", "D"));
        System.out.println("исходный: " + list);

        System.out.println("--- enhanced for + remove (CME) ---");
        try {
            for (String s : list) if (s.equals("B")) list.remove(s);
        } catch (ConcurrentModificationException e) {
            System.out.println("поймано: ConcurrentModificationException");
            System.out.println("список после падения: " + list);
        }

        System.out.println("--- исправление через Iterator ---");
        List<String> list2 = new ArrayList<>(List.of("A", "B", "C", "D"));
        Iterator<String> it = list2.iterator();
        while (it.hasNext()) if (it.next().equals("B")) it.remove();
        System.out.println("результат: " + list2);

        System.out.println("--- исправление через removeIf ---");
        List<String> list3 = new ArrayList<>(List.of("A", "B", "C", "D"));
        list3.removeIf(s -> s.equals("B"));
        System.out.println("результат: " + list3);
    }
}
