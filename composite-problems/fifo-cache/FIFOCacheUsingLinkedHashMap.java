import java.util.LinkedHashMap;
import java.util.Map;

public class FIFOCacheUsingLinkedHashMap {
    private final Map<Integer, Integer> cache;

    public FIFOCacheUsingLinkedHashMap(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        cache = new LinkedHashMap<Integer, Integer>(16, 0.75f, false) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Integer, Integer> eldest) {
                return size() > capacity;
            }
        };
    }

    public int get(int key) {
        return cache.getOrDefault(key, -1);
    }

    public void put(int key, int value) {
        cache.put(key, value);
    }
}
