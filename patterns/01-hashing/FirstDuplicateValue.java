import java.util.HashSet;
import java.util.Set;

class FirstDuplicateValue {
    public int firstDuplicateValue(int[] nums) {
        Set<Integer> set = new HashSet<>();
        for (int num : nums) {
            if (set.contains(num))
                return num;
            set.add(num);
        }
        return -1;
    }
}
