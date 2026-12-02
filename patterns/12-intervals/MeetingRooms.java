import java.util.Arrays;

class MeetingRooms {
    public boolean canAttendMeetings(int[][] intervals) {
        if (intervals.length < 2) {
            return true;
        }

        Arrays.sort(intervals, (a, b) -> Integer.compare(a[0], b[0]));

        int[] currentInterval = intervals[0];

        for (int i = 1; i < intervals.length; i++) {
            int currentIntervalEnd = currentInterval[1];

            int[] nextInterval = intervals[i];
            int nextIntervalStart = nextInterval[0];

            if (currentIntervalEnd > nextIntervalStart) {
                return false;
            }

            currentInterval = nextInterval;
        }

        return true;
    }
}
