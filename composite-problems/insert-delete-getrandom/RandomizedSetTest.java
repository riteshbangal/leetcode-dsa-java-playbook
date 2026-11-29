import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class RandomizedSetTest {
    public static void main(String[] args) {
        verifyEdgeCases();
        verifyRandomOperations();
        System.out.println("All RandomizedSet tests passed.");
    }

    private static void verifyEdgeCases() {
        RandomizedSet set = new RandomizedSet();
        expect(!set.remove(10), "Remove from empty set");
        expectEmpty(set);
        expect(set.insert(10), "Insert 10");
        expect(!set.insert(10), "Reject duplicate");
        expect(set.getRandom() == 10, "Singleton random");
        expect(set.insert(20), "Insert 20");
        expect(set.insert(30), "Insert 30");
        expect(set.insert(40), "Insert 40");

        expect(set.remove(20), "Remove middle value");
        expect(!set.remove(20), "Remove missing value");
        expect(set.remove(40), "Remove previously moved value");
        expect(set.remove(30), "Remove last value");
        expect(set.getRandom() == 10, "Remaining singleton");
        expect(set.remove(10), "Remove singleton");
        expectEmpty(set);

        expect(set.insert(0), "Insert zero");
        expect(set.insert(-1), "Insert negative value");
        expect(set.insert(Integer.MIN_VALUE), "Insert minimum integer");
        expect(set.insert(Integer.MAX_VALUE), "Insert maximum integer");
        expect(set.remove(0), "Remove first value");
        expect(set.insert(0), "Reinsert removed value");
        expect(set.remove(Integer.MAX_VALUE), "Remove moved maximum integer");
        expect(set.remove(Integer.MIN_VALUE), "Remove minimum integer");
        expect(set.remove(-1), "Remove negative value");
        expect(set.getRandom() == 0, "Remaining zero");
    }

    private static void verifyRandomOperations() {
        RandomizedSet set = new RandomizedSet();
        Set<Integer> reference = new HashSet<>();
        Random operations = new Random(380);

        for (int i = 0; i < 50000; i++) {
            int value = operations.nextInt(201) - 100;
            switch (operations.nextInt(3)) {
                case 0:
                    expect(set.insert(value) == reference.add(value), "Insert mismatch");
                    break;
                case 1:
                    expect(set.remove(value) == reference.remove(value), "Remove mismatch");
                    break;
                default:
                    if (!reference.isEmpty()) {
                        expect(reference.contains(set.getRandom()), "Random value not in set");
                    }
            }
        }

        for (int value = -100; value <= 100; value++) {
            expect(set.remove(value) == reference.remove(value), "Final membership mismatch");
        }
        expectEmpty(set);
    }

    private static void expectEmpty(RandomizedSet set) {
        try {
            set.getRandom();
        } catch (IllegalStateException expected) {
            return;
        }
        throw new AssertionError("Expected empty-set exception");
    }

    private static void expect(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
