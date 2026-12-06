import java.util.ArrayList;
import java.util.List;

class IntervalListIntersections {
    public int[][] intervalIntersection(int[][] firstList, int[][] secondList) {
        int first = 0;
        int second = 0;
        List<int[]> res = new ArrayList<>();

        while (first < firstList.length && second < secondList.length) {
            int[] firstCurrItem = firstList[first];
            int[] secondCurrItem = secondList[second];

            int intersectItemStart = Math.max(firstCurrItem[0], secondCurrItem[0]);
            int intersectItemEnd = Math.min(firstCurrItem[1], secondCurrItem[1]);

            if (intersectItemStart <= intersectItemEnd) {
                res.add(new int[]{intersectItemStart, intersectItemEnd});
            }

            if (firstCurrItem[1] < secondCurrItem[1]) {
                first++;
            } else {
                second++;
            }
        }

        return res.toArray(new int[0][]);
    }
}
