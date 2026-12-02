class TwoSum {
    public int[] twoSum(int[] nums, int target) {
    
        Map<Integer, Integer> seen = new HashMap<>();
        
        for (int i=0; i<nums.length; i++) {
            int curr = nums[i];
            int need = target - curr;
            if (seen.containsKey(need)) {
                return new int[]{seen.get(need), i};
            }
            
            seen.put(curr, i);
        }
        return new int[]{};
    }
}
