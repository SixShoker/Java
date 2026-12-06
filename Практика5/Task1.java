package JavaW.Practice5;

import java.util.*;

public class Task1 {
    public static void main(String[] args) {
        List<String> regs = new ArrayList<>();
        regs.add("A");
        regs.add("B");
        regs.add("C");
        regs.add(1, "B2");
        regs.remove("B");
        System.out.println("после вставки/удаления: " + regs);

        List<String> withDup = List.of("A", "B", "A", "C", "B");
        Set<String> seen = new HashSet<>();
        List<String> dups = new ArrayList<>();
        for (String s : withDup) if (!seen.add(s)) dups.add(s);
        System.out.println("дубликаты: " + dups);

        int n = 20_000;
        List<Integer> al = new ArrayList<>();
        List<Integer> ll = new LinkedList<>();
        for (int i = 0; i < n; i++) { al.add(i); ll.add(i); }

        for (int i = 0; i < 5; i++) { readByIndex(al, n); readByIndex(ll, n); traverse(al); traverse(ll); }

        long t1 = System.nanoTime(); readByIndex(al, n); long t2 = System.nanoTime();
        readByIndex(ll, n); long t3 = System.nanoTime();
        traverse(al); long t4 = System.nanoTime();
        traverse(ll); long t5 = System.nanoTime();

        System.out.printf("get by index: AL=%d ms, LL=%d ms%n", (t2 - t1) / 1_000_000, (t3 - t2) / 1_000_000);
        System.out.printf("traverse:    AL=%d ms, LL=%d ms%n", (t4 - t3) / 1_000_000, (t5 - t4) / 1_000_000);
    }

    static long readByIndex(List<Integer> l, int n) {
        long s = 0;
        for (int i = 0; i < n; i++) s += l.get(i);
        return s;
    }

    static long traverse(List<Integer> l) {
        long s = 0;
        for (int x : l) s += x;
        return s;
    }
}
