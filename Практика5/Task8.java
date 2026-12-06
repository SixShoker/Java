package JavaW.Practice5;

import java.util.*;

public class Task8 {
    public static void main(String[] args) {
        System.out.println("max(Integer): " + max(List.of(3, 1, 2)));
        System.out.println("max(String):  " + max(List.of("b", "a", "c")));
        System.out.println("max(Money):   " + max(List.of(new Money(5), new Money(9), new Money(1))));

        try {
            max(List.of());
        } catch (NoSuchElementException e) {
            System.out.println("max([]): empty");
        }
    }

    public static <T extends Comparable<? super T>> T max(Collection<? extends T> items) {
        if (items == null || items.isEmpty()) throw new NoSuchElementException();
        Iterator<? extends T> it = items.iterator();
        T best = it.next();
        while (it.hasNext()) {
            T cur = it.next();
            if (cur.compareTo(best) > 0) best = cur;
        }
        return best;
    }

    static final class Money implements Comparable<Money> {
        final int amount;
        Money(int amount) { this.amount = amount; }
        @Override public int compareTo(Money o) { return Integer.compare(amount, o.amount); }
        @Override public String toString() { return "Money(" + amount + ")"; }
    }
}
