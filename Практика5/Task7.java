package JavaW.Practice5;

import java.util.*;
import java.util.function.Function;

public class Task7 {
    public static void main(String[] args) {
        System.out.println("firstOrThrow: " + firstOrThrow(List.of("A", "B")));
        try {
            firstOrThrow(List.of());
        } catch (NoSuchElementException e) {
            System.out.println("firstOrThrow([]): " + e.getMessage());
        }

        List<Integer> nums = new ArrayList<>(List.of(1, 2, 3, 4));
        System.out.println("до swap: " + nums);
        swap(nums, 0, 3);
        System.out.println("после swap(0,3): " + nums);

        System.out.println("--- indexBy без конфликта ---");
        Map<Integer, String> m1 = indexBy(List.of("a", "bb", "ccc"), String::length);
        System.out.println(m1);

        System.out.println("--- indexBy с конфликтом ключей ---");
        try {
            indexBy(List.of("a", "bb", "cc"), String::length);
        } catch (IllegalStateException e) {
            System.out.println("поймано: " + e.getMessage());
        }
    }

    public static <T> T firstOrThrow(List<T> list) {
        if (list == null || list.isEmpty()) throw new NoSuchElementException("empty");
        return list.get(0);
    }

    public static <T> void swap(List<T> list, int i, int j) {
        Objects.checkIndex(i, list.size());
        Objects.checkIndex(j, list.size());
        T tmp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, tmp);
    }

    public static <T, K> Map<K, T> indexBy(List<T> list, Function<T, K> keyFn) {
        Map<K, T> map = new LinkedHashMap<>();
        for (T item : list) {
            K key = keyFn.apply(item);
            if (key == null) throw new IllegalArgumentException("null key");
            T prev = map.putIfAbsent(key, item);
            if (prev != null) throw new IllegalStateException("duplicate key: " + key);
        }
        return map;
    }
}