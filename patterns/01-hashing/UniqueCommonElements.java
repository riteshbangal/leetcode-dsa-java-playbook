class UniqueCommonElements {
    public int[] intersection(int[] nums1, int[] nums2) {
                
        Set<Integer> set = new HashSet<>();
        for(int num1: nums1)
            set.add(num1);
        
        Set<Integer> res = new HashSet<>();
        for(int num2 : nums2) {
            if (set.contains(num2))
                res.add(num2);
        }

        /*
        int[] ans = new int[res.size()];
        int i = 0;
        for (int ansItem : res) {
            ans[i++] = ansItem;
        }
        return ans;
        */
        return res.stream().
            mapToInt(Integer::intValue).toArray();
    }
}
