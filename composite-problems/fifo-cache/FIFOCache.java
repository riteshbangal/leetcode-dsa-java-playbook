import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

public class FIFOCache {
    private final int capacity;
    private final Map<Integer, Integer> cache = new HashMap<>();
    private final Queue<Integer> queue = new ArrayDeque<>();

    public FIFOCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.capacity = capacity;
    }

    public int get(int key) {
        return cache.getOrDefault(key, -1);
    }

    public void put(int key, int value) {
        if (cache.containsKey(key)) {
            cache.put(key, value);
            return;
        }

        if (cache.size() == capacity) {
            int oldest = queue.poll();
            cache.remove(oldest);
        }

        cache.put(key, value);
        queue.offer(key);
    }
}
