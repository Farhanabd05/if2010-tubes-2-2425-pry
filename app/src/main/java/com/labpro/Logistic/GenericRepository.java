package com.labpro.Logistic;
import java.util.Map;
import java.util.function.Function;
import java.util.HashMap;
/**
 * Generic repository class that can store any type of object
 * and retrieve it by its ID.
 *
 * @param <T> the type of objects to be stored in the repository
 */
public class GenericRepository<T>{
    protected final Map<Integer, T> dataStore = new HashMap<>();
    protected final Function<T, Integer> idGetter;

    public GenericRepository(Function<T, Integer> idGetter) {
        this.idGetter = idGetter;
    }
    public void add(T item) {
        assert item != null : "Item tidak boleh null";
        int id = idGetter.apply(item);
        assert id != 0 : "ID tidak boleh 0";
        dataStore.put(id, item);
    }
    public T get(int id) {
        return dataStore.get(id);
    }
    public void remove(int id) {
        dataStore.remove(id);
    }
    public boolean contains(int id) {
        return dataStore.containsKey(id);
    }
    public Map<Integer, T> getAll() {
        return new HashMap<>(dataStore);
    }
    public int size() {
        return dataStore.size();
    }
    public void clear() {
        dataStore.clear();
    }
    public boolean isEmpty() {
        return dataStore.isEmpty();
    }
    public void update(T item) {
        assert item != null : "Item tidak boleh null";
        int id = idGetter.apply(item);
        assert id != 0 : "ID tidak boleh 0";
        if (dataStore.containsKey(id)) {
            dataStore.put(id, item);
        } else {
            throw new IllegalArgumentException("Item with ID " + id + " does not exist.");
        }
    }
    // getLatestId() method to get the latest ID used in the repository
    public int getLatestId() {
        if (dataStore.isEmpty()) {
            return 0; // Return 0 if the repository is empty
        } else {
            return dataStore.keySet().stream()
                    .max(Integer::compareTo)
                    .orElse(0); // Return the maximum ID or 0 if no IDs are present
        }
    }

    public T getLastEntity() {
        if (dataStore.isEmpty()) {
            return null; // Return null if the repository is empty
        } else {
            int latestId = getLatestId();
            return dataStore.get(latestId); // Return the entity with the latest ID
        }
    }
}