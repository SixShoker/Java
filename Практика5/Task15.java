package JavaW.Practice5;

import java.util.*;

public class Task15 {
    public static void main(String[] args) {
        CourseGraph<String> g = new CourseGraph<>();
        g.addEdge("Math", "Algo");
        g.addEdge("Algo", "ML");
        g.addEdge("Math", "Stats");
        g.addEdge("Stats", "ML");
        System.out.println("граф: " + g);
        System.out.println("порядок: " + g.topologicalOrder());

        System.out.println("--- цикл ---");
        CourseGraph<String> cycle = new CourseGraph<>();
        cycle.addEdge("A", "B");
        cycle.addEdge("B", "C");
        cycle.addEdge("C", "A");
        System.out.println("граф: " + cycle);
        try {
            cycle.topologicalOrder();
        } catch (IllegalStateException e) {
            System.out.println("поймано: " + e.getMessage());
        }
    }
}

final class CourseGraph<T> {          // ← без public
    private final Map<T, Set<T>> adj = new LinkedHashMap<>();
    private final Map<T, Integer> indeg = new HashMap<>();

    public void addVertex(T v) {
        adj.computeIfAbsent(v, k -> new LinkedHashSet<>());
        indeg.putIfAbsent(v, 0);
    }

    public void addEdge(T from, T to) {
        addVertex(from);
        addVertex(to);
        if (adj.get(from).add(to)) indeg.merge(to, 1, Integer::sum);
    }

    public List<T> topologicalOrder() {
        Map<T, Integer> deg = new HashMap<>(indeg);
        Deque<T> queue = new ArrayDeque<>();
        for (var e : deg.entrySet()) if (e.getValue() == 0) queue.add(e.getKey());

        List<T> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            T v = queue.poll();
            order.add(v);
            for (T next : adj.getOrDefault(v, Set.of())) {
                if (deg.merge(next, -1, Integer::sum) == 0) queue.add(next);
            }
        }
        if (order.size() != adj.size()) {
            throw new IllegalStateException("Cycle detected: " + findCycle());
        }
        return order;
    }

    public List<T> findCycle() {
        Set<T> visited = new HashSet<>();
        LinkedHashSet<T> stack = new LinkedHashSet<>();
        for (T v : adj.keySet()) {
            List<T> cycle = dfs(v, visited, stack);
            if (cycle != null) return cycle;
        }
        return List.of();
    }

    private List<T> dfs(T v, Set<T> visited, LinkedHashSet<T> stack) {
        if (stack.contains(v)) {
            List<T> path = new ArrayList<>(stack);
            path.add(v);
            return path.subList(path.indexOf(v), path.size());
        }
        if (!visited.add(v)) return null;
        stack.add(v);
        for (T next : adj.getOrDefault(v, Set.of())) {
            List<T> c = dfs(next, visited, stack);
            if (c != null) return c;
        }
        stack.remove(v);
        return null;
    }

    @Override
    public String toString() {
        return adj.toString();
    }
}