import java.util.ArrayList;
import java.util.List;

class InsertInterval {
    public int[][] insert(int[][] intervals, int[] newInterval) {
        List<int[]> resIntervals = new ArrayList<>();
        boolean toBeInserted = true;

        for (int i = 0; i < intervals.length; i++) {
            int[] currentInterval = intervals[i];
            int currentIntervalStart = currentInterval[0];
            int currentIntervalEnd = currentInterval[1];

            int newIntervalStart = newInterval[0];
            int newIntervalEnd = newInterval[1];

            if (newIntervalStart > currentIntervalEnd) {
                resIntervals.add(currentInterval);
            } else if (newIntervalEnd < currentIntervalStart) {
                if (toBeInserted) {
                    resIntervals.add(newInterval);
                    toBeInserted = false;
                }

                resIntervals.add(currentInterval);
            } else {
                newInterval[0] = Math.min(newIntervalStart, currentIntervalStart);
                newInterval[1] = Math.max(newIntervalEnd, currentIntervalEnd);
            }
        }

        if (toBeInserted) {
            resIntervals.add(newInterval);
        }

        return resIntervals.toArray(new int[0][]);
    }
}
