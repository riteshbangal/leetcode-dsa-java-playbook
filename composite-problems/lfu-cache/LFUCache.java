import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;

public class LFUCache {
    private static class Node {
        int value;
        int frequency = 1;

        Node(int value) {
            this.value = value;
        }
    }

    private final int capacity;
    private int minFrequency;
    private final Map<Integer, Node> cache = new HashMap<>();
    private final Map<Integer, LinkedHashSet<Integer>> frequencyMap = new HashMap<>();

    public LFUCache(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity must be nonnegative");
        }
        this.capacity = capacity;
    }

    public int get(int key) {
        Node node = cache.get(key);
        if (node == null) return -1;
        increaseFrequency(key, node);
        return node.value;
    }

    public void put(int key, int value) {
        if (capacity == 0) return;
        Node node = cache.get(key);
        if (node != null) {
            node.value = value;
            increaseFrequency(key, node);
            return;
        }
        if (cache.size() == capacity) {
            evictLFU();
        }
        cache.put(key, new Node(value));
        frequencyMap.computeIfAbsent(1, f -> new LinkedHashSet<>()).add(key);
        minFrequency = 1;
    }

    private void increaseFrequency(int key, Node node) {
        int oldFrequency = node.frequency;
        LinkedHashSet<Integer> keys = frequencyMap.get(oldFrequency);
        keys.remove(key);

        if (keys.isEmpty()) {
            frequencyMap.remove(oldFrequency);
            if (minFrequency == oldFrequency) {
                minFrequency++;
            }
        }

        node.frequency++;
        frequencyMap.computeIfAbsent(node.frequency, f -> new LinkedHashSet<>()).add(key);
    }

    private void evictLFU() {
        LinkedHashSet<Integer> keys = frequencyMap.get(minFrequency);
        int victim = keys.iterator().next();
        keys.remove(victim);
        if (keys.isEmpty()) {
            frequencyMap.remove(minFrequency);
        }
        cache.remove(victim);
    }
}
