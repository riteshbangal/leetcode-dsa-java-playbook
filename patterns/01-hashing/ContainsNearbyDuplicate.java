import java.util.HashMap;
import java.util.Map;

class ContainsNearbyDuplicate {
    public boolean containsNearbyDuplicate(int[] nums, int k) {
        if (k <= 0)
            return false;

        Map<Integer, Integer> map = new HashMap<>();

        for (int i = 0; i < nums.length; i++) {
            int num = nums[i];

            if (map.containsKey(num)) {
                int previousIndex = map.get(num);
                if (i - previousIndex <= k)
                    return true;
            }

            map.put(num, i);
        }

        return false;
    }
}
