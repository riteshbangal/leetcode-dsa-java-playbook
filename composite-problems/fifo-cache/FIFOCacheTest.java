import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.IntUnaryOperator;

public class FIFOCacheTest {
    public static void main(String[] args) {
        FIFOCache manual = new FIFOCache(2);
        verify(manual::get, manual::put);
        FIFOCacheUsingLinkedHashMap builtIn = new FIFOCacheUsingLinkedHashMap(2);
        verify(builtIn::get, builtIn::put);

        FIFOCache single = new FIFOCache(1);
        verifySingle(single::get, single::put);
        FIFOCacheUsingLinkedHashMap singleBuiltIn = new FIFOCacheUsingLinkedHashMap(1);
        verifySingle(singleBuiltIn::get, singleBuiltIn::put);

        for (int capacity : new int[]{1, 2, 5, 20}) {
            FIFOCache first = new FIFOCache(capacity);
            compare(capacity, first::get, first::put);
            FIFOCacheUsingLinkedHashMap second = new FIFOCacheUsingLinkedHashMap(capacity);
            compare(capacity, second::get, second::put);
        }

        expectInvalid(() -> new FIFOCache(0));
        expectInvalid(() -> new FIFOCache(-1));
        expectInvalid(() -> new FIFOCacheUsingLinkedHashMap(0));
        expectInvalid(() -> new FIFOCacheUsingLinkedHashMap(-1));
        System.out.println("All FIFO cache tests passed.");
    }

    private static void verify(IntUnaryOperator get, BiConsumer<Integer, Integer> put) {
        expect(-1, get.applyAsInt(1));
        put.accept(1, 10);
        put.accept(2, 20);
        expect(10, get.applyAsInt(1));
        expect(10, get.applyAsInt(1));
        put.accept(1, 11);
        expect(11, get.applyAsInt(1));
        put.accept(3, 30);
        expect(-1, get.applyAsInt(1)); // Reads and updates do not refresh order.
        expect(20, get.applyAsInt(2));
        expect(30, get.applyAsInt(3));
        put.accept(1, 100); // Reinsert a previously evicted key.
        expect(-1, get.applyAsInt(2));
        expect(100, get.applyAsInt(1));
        put.accept(0, 0);
        expect(-1, get.applyAsInt(3));
        expect(0, get.applyAsInt(0));
        expect(100, get.applyAsInt(1));
    }

    private static void verifySingle(IntUnaryOperator get, BiConsumer<Integer, Integer> put) {
        put.accept(1, 10);
        put.accept(1, 11);
        expect(11, get.applyAsInt(1));
        put.accept(2, 20);
        expect(-1, get.applyAsInt(1));
        expect(20, get.applyAsInt(2));
    }

    private static void compare(int capacity, IntUnaryOperator get, BiConsumer<Integer, Integer> put) {
        List<int[]> model = new ArrayList<>();
        Random random = new Random(146 + capacity);
        for (int i = 0; i < 10000; i++) {
            int key = random.nextInt(25);
            int[] entry = null;
            for (int[] candidate : model) {
                if (candidate[0] == key) {
                    entry = candidate;
                    break;
                }
            }
            if (random.nextBoolean()) {
                int value = random.nextInt(1000);
                if (entry != null) {
                    entry[1] = value;
                } else {
                    if (model.size() == capacity) model.remove(0);
                    model.add(new int[]{key, value});
                }
                put.accept(key, value);
            } else {
                expect(entry == null ? -1 : entry[1], get.applyAsInt(key));
            }
        }
        for (int key = 0; key < 25; key++) {
            int expected = -1;
            for (int[] entry : model) {
                if (entry[0] == key) {
                    expected = entry[1];
                    break;
                }
            }
            expect(expected, get.applyAsInt(key));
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
