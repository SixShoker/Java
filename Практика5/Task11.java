package JavaW.Practice5;

import java.util.*;

public class Task11 {
    public static void main(String[] args) {
        Map<Integer, String> catalog = new HashMap<>();
        catalog.put(1, "Course A");
        System.out.println("каталог: " + catalog.get(1));

        NavigableMap<Integer, String> leaderboard = new TreeMap<>();
        leaderboard.put(100, "Alice");
        leaderboard.put(250, "Bob");
        System.out.println("leaderboard first: " + leaderboard.firstEntry());

        Queue<String> queue = new ArrayDeque<>();
        queue.offer("task1");
        System.out.println("queue poll: " + queue.poll());

        Set<String> tags = new LinkedHashSet<>();
        tags.add("music");
        tags.add("sport");
        tags.add("music");
        System.out.println("tags: " + tags);

        NavigableMap<Integer, String> range = new TreeMap<>();
        range.put(10, "a");
        range.put(20, "b");
        range.put(30, "c");
        System.out.println("range 15..30: " + range.subMap(15, true, 30, true));

        List<String> list = new ArrayList<>();
        list.add("x");
        System.out.println("list get(0): " + list.get(0));
    }
}