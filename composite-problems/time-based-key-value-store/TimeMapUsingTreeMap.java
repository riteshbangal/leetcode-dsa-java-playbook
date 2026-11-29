import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

public class TimeMapUsingTreeMap {
    private final Map<String, NavigableMap<Integer, String>> map = new HashMap<>();

    public TimeMapUsingTreeMap() {
    }

    // Supports unordered timestamps. Duplicate timestamps overwrite the value.
    public void set(String key, String value, int timestamp) {
        map.computeIfAbsent(key, k -> new TreeMap<>())
           .put(timestamp, value);
    }

    public String get(String key, int timestamp) {
        NavigableMap<Integer, String> entries = map.get(key);
        if (entries == null) {
            return "";
        }

        Map.Entry<Integer, String> entry = entries.floorEntry(timestamp);
        return entry == null ? "" : entry.getValue();
    }
}
