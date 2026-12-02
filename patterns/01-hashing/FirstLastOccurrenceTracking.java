class FirstLastOccurrenceTracking {
    public int[] firstLastOccurrence(String s, char target) {
        int first = -1;
        int last = -1;
        
        for (int i=0; i<s.length(); i++) {
            if (s.charAt(i) == target) {
                if (first == -1)
                    first = i;
        
                last = i;
            }
        }
        
        return new int[]{first, last};
    }

}
