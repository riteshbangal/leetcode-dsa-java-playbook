class Solution {
    public int findCelebrity(int[][] M) {
        int n = M.length;
        if (n == 0) {
            return -1;
        }

        // Phase 1: Eliminate one person per comparison.
        int candidate = 0;
        for (int i = 1; i < n; i++) {
            if (M[candidate][i] == 1) {
                candidate = i;
            }
        }

        // Phase 2: Verify both celebrity conditions.
        for (int i = 0; i < n; i++) {
            if (i == candidate) {
                continue;
            }

            if (M[candidate][i] == 1 || M[i][candidate] == 0) {
                return -1;
            }
        }

        return candidate;
    }
}
