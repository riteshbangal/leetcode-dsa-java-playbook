import java.util.HashMap;
import java.util.Map;

public class LFUCacheUsingDoublyLinkedList {
    private static class Node {
        final int key;
        int value;
        int frequency = 1;
        Node prev, next;

        Node(int key, int value) {
            this.key = key;
            this.value = value;
        }
    }

    private static class DoublyLinkedList {
        private final Node head = new Node(0, 0);
        private final Node tail = new Node(0, 0);

        DoublyLinkedList() {
            head.next = tail;
            tail.prev = head;
        }

        void addToFront(Node node) {
            node.prev = head;
            node.next = head.next;
            head.next.prev = node;
            head.next = node;
        }

        void remove(Node node) {
            node.prev.next = node.next;
            node.next.prev = node.prev;
            node.prev = null;
            node.next = null;
        }

        Node removeLast() {
            Node node = tail.prev;
            remove(node);
            return node;
        }

        boolean isEmpty() {
            return head.next == tail;
        }
    }

    private final int capacity;
    private int minFrequency;
    private final Map<Integer, Node> cache = new HashMap<>();
    private final Map<Integer, DoublyLinkedList> frequencyMap = new HashMap<>();

    public LFUCacheUsingDoublyLinkedList(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity must be nonnegative");
        }
        this.capacity = capacity;
    }

    public int get(int key) {
        Node node = cache.get(key);
        if (node == null) return -1;
        increaseFrequency(node);
        return node.value;
    }

    public void put(int key, int value) {
        if (capacity == 0) return;
        Node node = cache.get(key);
        if (node != null) {
            node.value = value;
            increaseFrequency(node);
            return;
        }
        if (cache.size() == capacity) {
            evictLFU();
        }
        Node newNode = new Node(key, value);
        cache.put(key, newNode);
        frequencyMap.computeIfAbsent(1, f -> new DoublyLinkedList()).addToFront(newNode);
        minFrequency = 1;
    }

    private void increaseFrequency(Node node) {
        int oldFrequency = node.frequency;
        DoublyLinkedList bucket = frequencyMap.get(oldFrequency);
        bucket.remove(node);
        if (bucket.isEmpty()) {
            frequencyMap.remove(oldFrequency);
            if (minFrequency == oldFrequency) {
                minFrequency++;
            }
        }
        node.frequency++;
        frequencyMap.computeIfAbsent(node.frequency, f -> new DoublyLinkedList()).addToFront(node);
    }

    private void evictLFU() {
        DoublyLinkedList bucket = frequencyMap.get(minFrequency);
        Node victim = bucket.removeLast();
        cache.remove(victim.key);
        if (bucket.isEmpty()) {
            frequencyMap.remove(minFrequency);
        }
    }
}
