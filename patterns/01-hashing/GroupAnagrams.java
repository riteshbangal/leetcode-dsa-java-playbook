import java.util.List;

class GroupAnagrams {
    public List<List<String>> groupAnagrams(String[] strs) {

        Map<String, List<String>> groupMap = new HashMap<>();
        for (String str : strs) {
            String sortedStr = sortStr(str);
            if (groupMap.containsKey(sortedStr)) {
                groupMap.get(sortedStr).add(str);
            } else {
                List<String> strList = new ArrayList<>();
                strList.add(str);
                groupMap.put(sortedStr, strList);
            }
        }

        List<List<String>> ans = new ArrayList<>();
        for (String key : groupMap.keySet()) {
           ans.add(groupMap.get(key));
        }

        return ans;
        
    }

    private String sortStr(String str) {
        char[] charArray = str.toCharArray();
        Arrays.sort(charArray);
        return new String(charArray);
    }
}
