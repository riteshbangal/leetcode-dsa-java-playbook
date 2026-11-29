import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TimeMap {
    private static class Entry {
        final int timestamp;
        final String value;

        Entry(int timestamp, String value) {
            this.timestamp = timestamp;
            this.value = value;
        }
    }

    private final Map<String, List<Entry>> map = new HashMap<>();

    public TimeMap() {
    }

    // Assumes set timestamps are strictly increasing.
    public void set(String key, String value, int timestamp) {
        map.computeIfAbsent(key, k -> new ArrayList<>())
           .add(new Entry(timestamp, value));
    }

    public String get(String key, int timestamp) {
        List<Entry> entries = map.get(key);
        if (entries == null) {
            return "";
        }

        int left = 0;
        int right = entries.size() - 1;
        String result = "";

        while (left <= right) {
            int mid = left + (right - left) / 2;
            Entry entry = entries.get(mid);

            if (entry.timestamp <= timestamp) {
                result = entry.value;
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }

        return result;
    }
}
