package JavaW.Practice5;

import java.util.*;

public class Task14 {
    public static void main(String[] args) {
        LruCache<Integer, String> c = new LruCache<>(2);
        c.put(1, "a");
        c.put(2, "b");
        System.out.println("после put 1,2: " + c);

        c.get(1);
        System.out.println("после get(1): " + c);

        c.put(3, "c");
        System.out.println("после put(3): " + c);
        System.out.println("get(1): " + c.get(1));
        System.out.println("get(2): " + c.get(2));

        try { c.put(null, "x"); } catch (NullPointerException e) { System.out.println("put(null,x): NPE"); }
        try { c.put(4, null); } catch (NullPointerException e) { System.out.println("put(4,null): NPE"); }
    }
}

final class LruCache<K, V> {
    private final int capacity;
    private final LinkedHashMap<K, V> map;

    public LruCache(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity <= 0");
        this.capacity = capacity;
        this.map = new LinkedHashMap<>(capacity, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > LruCache.this.capacity;
            }
        };
    }

    public V get(K key) {
        Objects.requireNonNull(key);
        return map.get(key);
    }

    public void put(K key, V value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        map.put(key, value);
    }

    public int size() { return map.size(); }

    @Override
    public String toString() { return map.toString(); }
}