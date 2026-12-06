package JavaW.Practice5;

import java.util.*;

public class Task2 {
    public static void main(String[] args) {
        List<String> codes = List.of("CS101", "MA101", "CS101", "PH101", "MA101");
        System.out.println("исходный список: " + codes);

        Set<String> unique = new LinkedHashSet<>(codes);
        System.out.println("уникальные с порядком: " + unique);
    }
}
