package JavaW.Practice5;

import java.util.*;

public class Task12 {
    public static void main(String[] args) {
        Repository<Integer, String> repo = new InMemoryRepository<>();

        repo.save(1, "A");
        repo.save(2, "B");
        System.out.println("findById(1): " + repo.findById(1));
        System.out.println("findAll:     " + repo.findAll());

        System.out.println("--- повторный save (upsert) ---");
        repo.save(1, "A2");
        System.out.println("findById(1): " + repo.findById(1));

        System.out.println("--- findAll возвращает копию ---");
        List<String> snapshot = repo.findAll();
        try {
            snapshot.add("HACK");
        } catch (UnsupportedOperationException e) {
            System.out.println("нельзя изменить: UnsupportedOperationException");
        }

        System.out.println("--- null ---");
        try {
            repo.save(null, "X");
        } catch (NullPointerException e) {
            System.out.println("save(null): NullPointerException");
        }
        try {
            repo.save(3, null);
        } catch (NullPointerException e) {
            System.out.println("save(3, null): NullPointerException");
        }

        System.out.println("deleteById(2): " + repo.deleteById(2));
        System.out.println("findAll:       " + repo.findAll());
    }
}

interface Repository<ID, T> {
    void save(ID id, T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    boolean deleteById(ID id);
}

final class InMemoryRepository<ID, T> implements Repository<ID, T> {
    private final Map<ID, T> store = new HashMap<>();

    @Override
    public void save(ID id, T entity) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(entity);
        store.put(id, entity);
    }

    @Override
    public Optional<T> findById(ID id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public boolean deleteById(ID id) {
        Objects.requireNonNull(id);
        return store.remove(id) != null;
    }
}