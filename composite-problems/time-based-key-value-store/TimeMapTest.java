import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiFunction;

public class TimeMapTest {
    @FunctionalInterface
    private interface Setter {
        void set(String key, String value, int timestamp);
    }

    private static class Record {
        final String key;
        final String value;
        final int timestamp;

        Record(String key, String value, int timestamp) {
            this.key = key;
            this.value = value;
            this.timestamp = timestamp;
        }
    }

    public static void main(String[] args) {
        TimeMap first = new TimeMap();
        verify(first::set, first::get);
        TimeMapUsingTreeMap second = new TimeMapUsingTreeMap();
        verify(second::set, second::get);

        TimeMap randomFirst = new TimeMap();
        compare(randomFirst::set, randomFirst::get);
        TimeMapUsingTreeMap randomSecond = new TimeMapUsingTreeMap();
        compare(randomSecond::set, randomSecond::get);

        verifyUnordered();
        System.out.println("All TimeMap tests passed.");
    }

    private static void verify(Setter set, BiFunction<String, Integer, String> get) {
        expect("", get.apply("missing", 1));
        set.set("price", "100", 1);
        set.set("stock", "50", 2);
        set.set("price", "200", 4);
        set.set("stock", "75", 5);
        set.set("price", "300", 8);

        expect("", get.apply("price", 0));
        expect("100", get.apply("price", 1));
        expect("100", get.apply("price", 3));
        expect("200", get.apply("price", 4));
        expect("200", get.apply("price", 6));
        expect("300", get.apply("price", 8));
        expect("300", get.apply("price", 100));
        expect("", get.apply("stock", 1));
        expect("50", get.apply("stock", 4));
        expect("75", get.apply("stock", 5));
        expect("", get.apply("unknown", 10));
        expect("100", get.apply("price", 1)); // Queries can go backward in time.
        set.set("price", "300", 10); // Repeated values at distinct timestamps.
        expect("300", get.apply("price", 10));
        set.set("single", "one", 12);
        expect("", get.apply("single", 11));
        expect("one", get.apply("single", 12));
        expect("one", get.apply("single", 13));
    }

    private static void compare(Setter set, BiFunction<String, Integer, String> get) {
        List<Record> reference = new ArrayList<>();
        Random random = new Random(981);
        int timestamp = 0;
        for (int i = 0; i < 10000; i++) {
            String key = "k" + random.nextInt(12);
            if (random.nextBoolean()) {
                timestamp += 1 + random.nextInt(4);
                String value = "v" + random.nextInt(100);
                reference.add(new Record(key, value, timestamp));
                set.set(key, value, timestamp);
            } else {
                int target = 1 + random.nextInt(timestamp + 10);
                expect(scan(reference, key, target), get.apply(key, target));
            }
        }
    }

    private static String scan(List<Record> records, String key, int target) {
        int best = Integer.MIN_VALUE;
        String result = "";
        for (Record record : records) {
            if (record.key.equals(key) && record.timestamp <= target
                    && record.timestamp >= best) {
                best = record.timestamp;
                result = record.value;
            }
        }
        return result;
    }

    private static void verifyUnordered() {
        TimeMapUsingTreeMap map = new TimeMapUsingTreeMap();
        map.set("price", "300", 8);
        map.set("price", "100", 1);
        map.set("price", "200", 4);
        expect("100", map.get("price", 2));
        expect("200", map.get("price", 6));
        expect("300", map.get("price", 9));
        map.set("price", "250", 4);
        expect("250", map.get("price", 4));
        expect("250", map.get("price", 7));
    }

    private static void expect(String expected, String actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected '" + expected + "', got '" + actual + "'");
        }
    }
}
