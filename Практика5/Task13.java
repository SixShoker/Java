package JavaW.Practice5;

import java.util.*;

public class Task13 {
    public static void main(String[] args) {
        TagIndex idx = new TagIndex();
        idx.addCourse("C1", Set.of("music", "family"));
        idx.addCourse("C2", Set.of("music"));
        idx.addCourse("C3", Set.of("music", "family"));
        System.out.println("индекс: " + idx);

        System.out.println("пересечение [music, family]: " + idx.intersect(Set.of("music", "family")));
        System.out.println("пересечение [music]:         " + idx.intersect(Set.of("music")));
        System.out.println("пересечение [sport]:         " + idx.intersect(Set.of("sport")));

        idx.removeCourse("C1", Set.of("music", "family"));
        System.out.println("после удаления C1: " + idx);

        idx.removeCourse("C2", Set.of("music"));
        System.out.println("после удаления C2 (тег music пуст, удалён): " + idx);
    }
}

final class TagIndex {
    private final Map<String, Set<String>> index = new HashMap<>();

    public void addCourse(String courseId, Set<String> tags) {
        for (String tag : tags) {
            index.computeIfAbsent(tag, k -> new HashSet<>()).add(courseId);
        }
    }

    public void removeCourse(String courseId, Set<String> tags) {
        for (String tag : tags) {
            Set<String> ids = index.get(tag);
            if (ids == null) continue;
            ids.remove(courseId);
            if (ids.isEmpty()) index.remove(tag);
        }
    }

    public Set<String> intersect(Set<String> tags) {
        if (tags.isEmpty()) return Set.of();
        Iterator<String> it = tags.iterator();
        Set<String> result = new HashSet<>(index.getOrDefault(it.next(), Set.of()));
        while (it.hasNext() && !result.isEmpty()) {
            result.retainAll(index.getOrDefault(it.next(), Set.of()));
        }
        return result;
    }

    @Override
    public String toString() {
        return index.toString();
    }
}