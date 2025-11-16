package algorithms;

import java.util.*;

public class Closet {
    public static Map<Set<String>, Integer> closedItemsets(Map<Set<String>, Integer> freq) {
        Map<Set<String>, Integer> closed = new HashMap<>();
        List<Map.Entry<Set<String>, Integer>> list = new ArrayList<>(freq.entrySet());
        for (int i = 0; i < list.size(); i++) {
            Set<String> A = list.get(i).getKey();
            int supA = list.get(i).getValue();
            boolean isClosed = true;
            for (int j = 0; j < list.size(); j++) {
                if (i == j) continue;
                Set<String> B = list.get(j).getKey();
                int supB = list.get(j).getValue();
                if (B.containsAll(A) && supA == supB) { isClosed = false; break; }
            }
            if (isClosed) closed.put(A, supA);
        }
        return closed;
    }
}
