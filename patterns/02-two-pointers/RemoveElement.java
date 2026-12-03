class RemoveElement {
    public int removeElement(int[] nums, int val) {
        int slow = 0;

        for (int num : nums) {
            // nums[0 ... slow-1] contains exactly the retained values
            // from the already-processed input, in their original order.
            if (num != val) {
                nums[slow] = num;
                slow++;
            }
        }

        return slow;
    }
}
