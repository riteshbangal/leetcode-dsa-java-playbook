class LongestConsecutiveSequence {
    public int longestConsecutive(int[] nums) {
        Set<Integer> set = new HashSet<>();
        for (int num : nums)
            set.add(num);

        int maxCount = 0;
        
        for (int currVal : set) {
            if (!set.contains(currVal-1)) {
                int count = 0;
                while(set.contains(currVal) && currVal < Integer.MAX_VALUE-1) {
                    currVal++;
                    count++;
                }
                maxCount = Math.max(maxCount, count);
            }
        }   
        return maxCount;
    }
}
