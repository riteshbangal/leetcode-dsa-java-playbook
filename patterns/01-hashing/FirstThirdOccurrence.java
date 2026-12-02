import java.util.HashMap;
import java.util.Map;

class FirstThirdOccurrence {
    public int firstValueWithThirdOccurrence(int[] nums) {
        Map<Integer, Integer> freq = new HashMap<>();

        for (int num : nums) {
            int count = freq.getOrDefault(num, 0) + 1;
            freq.put(num, count);

            if (count == 3)
                return num;
        }

        return -1;
    }
}
