class ValidAnagram {
    public boolean isAnagram(String s, String t) {
        
        if (s.length() != t.length())
            return false;

        Map<Character, Integer> freq = new HashMap<>();
        for (int i=0; i<s.length(); i++) {
            char currChar = s.charAt(i);
            freq.put(currChar, freq.getOrDefault(currChar, 0) + 1);
        }

        for (int i=0; i<t.length(); i++) {
            char currChar = t.charAt(i);
            int currCharFreq = freq.getOrDefault(currChar, 0) - 1;
            if (currCharFreq < 0)   
                return false;
            freq.put(currChar, currCharFreq);
        }

        return true;  
    }
}
