import java.util.function.IntUnaryOperator;
import java.util.function.BiConsumer;

public class LRUCacheTest {
    public static void main(String[] args) {
        LRUCache manual = new LRUCache(2);
        verify(manual::get, manual::put);
        LRUCacheUsingLinkedHashMap builtIn = new LRUCacheUsingLinkedHashMap(2);
        verify(builtIn::get, builtIn::put);

        LRUCache single = new LRUCache(1);
        verifySingle(single::get, single::put);
        LRUCacheUsingLinkedHashMap singleBuiltIn = new LRUCacheUsingLinkedHashMap(1);
        verifySingle(singleBuiltIn::get, singleBuiltIn::put);

        expectInvalid(() -> new LRUCache(0));
        expectInvalid(() -> new LRUCacheUsingLinkedHashMap(0));
        System.out.println("All LRU cache tests passed.");
    }

    private static void verify(IntUnaryOperator get, BiConsumer<Integer, Integer> put) {
        expect(-1, get.applyAsInt(1));
        put.accept(1, 10);
        put.accept(2, 20);
        expect(10, get.applyAsInt(1));
        put.accept(3, 30);
        expect(-1, get.applyAsInt(2));
        put.accept(1, 11);
        expect(11, get.applyAsInt(1));
        expect(11, get.applyAsInt(1));
        put.accept(3, 33); // Updating an existing key refreshes recency.
        put.accept(4, 40);
        expect(-1, get.applyAsInt(1));
        expect(33, get.applyAsInt(3));
        expect(40, get.applyAsInt(4));
        put.accept(0, 0);
        expect(-1, get.applyAsInt(3));
        expect(0, get.applyAsInt(0));
    }

    private static void verifySingle(IntUnaryOperator get, BiConsumer<Integer, Integer> put) {
        put.accept(1, 10);
        put.accept(1, 11);
        expect(11, get.applyAsInt(1));
        put.accept(2, 20);
        expect(-1, get.applyAsInt(1));
        expect(20, get.applyAsInt(2));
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
