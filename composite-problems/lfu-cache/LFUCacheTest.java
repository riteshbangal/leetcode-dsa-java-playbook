import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.IntUnaryOperator;

public class LFUCacheTest {
    public static void main(String[] args) {
        LFUCache cache = new LFUCache(2);
        verify(cache::get, cache::put);
        LFUCacheUsingDoublyLinkedList manual = new LFUCacheUsingDoublyLinkedList(2);
        verify(manual::get, manual::put);

        for (int capacity : new int[]{0, 1, 2, 5, 20}) {
            LFUCache first = new LFUCache(capacity);
            compare(capacity, first::get, first::put);
            LFUCacheUsingDoublyLinkedList second = new LFUCacheUsingDoublyLinkedList(capacity);
            compare(capacity, second::get, second::put);
        }
        expectInvalid(() -> new LFUCache(-1));
        expectInvalid(() -> new LFUCacheUsingDoublyLinkedList(-1));
        System.out.println("All LFU cache tests passed.");
    }

    private static void verify(IntUnaryOperator get, BiConsumer<Integer, Integer> put) {
        expect(-1, get.applyAsInt(1));
        put.accept(1, 10);
        put.accept(2, 20);
        expect(10, get.applyAsInt(1));
        put.accept(3, 30);
        expect(-1, get.applyAsInt(2));
        expect(30, get.applyAsInt(3));
        put.accept(4, 40);
        expect(-1, get.applyAsInt(1)); // LRU tie at frequency 2.
        expect(30, get.applyAsInt(3));
        put.accept(4, 44); // Update increases frequency and refreshes recency.
        expect(44, get.applyAsInt(4));
        put.accept(5, 50); // Both at frequency 3; key 3 is older.
        expect(-1, get.applyAsInt(3));
        expect(44, get.applyAsInt(4));
        expect(50, get.applyAsInt(5));
    }

    private static void compare(int capacity, IntUnaryOperator get, BiConsumer<Integer, Integer> put) {
        Reference reference = new Reference(capacity);
        Random random = new Random(460 + capacity);
        for (int i = 0; i < 10000; i++) {
            int key = random.nextInt(25);
            if (random.nextBoolean()) {
                int value = random.nextInt(1000);
                reference.put(key, value);
                put.accept(key, value);
            } else {
                expect(reference.get(key), get.applyAsInt(key));
            }
        }
        for (int key = 0; key < 25; key++) {
            expect(reference.get(key), get.applyAsInt(key));
        }
    }

    private static class Reference {
        private static class Entry {
            int value, frequency;
            long lastAccess;
            Entry(int value, long time) {
                this.value = value;
                frequency = 1;
                lastAccess = time;
            }
        }
        private final int capacity;
        private final Map<Integer, Entry> entries = new HashMap<>();
        private long clock;

        Reference(int capacity) {
            this.capacity = capacity;
        }

        int get(int key) {
            Entry entry = entries.get(key);
            if (entry == null) return -1;
            entry.frequency++;
            entry.lastAccess = ++clock;
            return entry.value;
        }

        void put(int key, int value) {
            if (capacity == 0) return;
            Entry entry = entries.get(key);
            if (entry != null) {
                entry.value = value;
                entry.frequency++;
                entry.lastAccess = ++clock;
                return;
            }
            if (entries.size() == capacity) {
                Integer victim = null;
                for (Map.Entry<Integer, Entry> candidate : entries.entrySet()) {
                    Entry best = victim == null ? null : entries.get(victim);
                    Entry current = candidate.getValue();
                    if (best == null || current.frequency < best.frequency
                            || (current.frequency == best.frequency && current.lastAccess < best.lastAccess)) {
                        victim = candidate.getKey();
                    }
                }
                entries.remove(victim);
            }
            entries.put(key, new Entry(value, ++clock));
        }
    }

    private static void expect(int expected, int actual) {
        if (expected != actual) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }

    private static void expectInvalid(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException");
    }
}
