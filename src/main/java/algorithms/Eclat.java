package algorithms;

import model.Transaction;
import java.util.*;

public class Eclat {

    public static class Result {
        public Map<Set<String>, Integer> frequentItemsets;
        public List<Apriori.Rule> rulesEquivalent; // reuse Apriori.Rule for printing convenience
        public double runtimeSeconds;
        public int nTransactions;
    }

    public static Result run(List<Transaction> txns, double minSupport, double minConfidence) {
        long t0 = System.nanoTime();
        Result res = new Result();
        res.nTransactions = txns.size();
        int minCount = Math.max(1, (int)Math.ceil(minSupport * txns.size()));

        Map<String, Set<Integer>> tidsets = new HashMap<>();
        for (int tid = 0; tid < txns.size(); tid++) {
            for (String item : txns.get(tid).getItems()) {
                tidsets.computeIfAbsent(item, k -> new HashSet<>()).add(tid);
            }
        }

        Map<Set<String>, Integer> freq = new HashMap<>();
        List<Map.Entry<String, Set<Integer>>> items = new ArrayList<>(tidsets.entrySet());
        items.sort(Comparator.comparingInt(e -> e.getValue().size()));

        dfs(new LinkedHashSet<>(), null, items, freq, minCount);

        List<Apriori.Rule> rules = new ArrayList<>();
        for (Map.Entry<Set<String>, Integer> e : freq.entrySet()) {
            Set<String> itemset = e.getKey();
            int supCount = e.getValue();
            if (itemset.size() < 2) continue;
            List<String> itemsList = new ArrayList<>(itemset);
            int len = itemsList.size();
            for (int mask = 1; mask < (1<<len)-1; mask++) {
                Set<String> antecedent = new LinkedHashSet<>();
                for (int i = 0; i < len; i++) if ((mask & (1<<i)) != 0) antecedent.add(itemsList.get(i));
                Set<String> consequent = new LinkedHashSet<>(itemset); consequent.removeAll(antecedent);
                int antecedentCount = freq.getOrDefault(antecedent, 0);
                if (antecedentCount == 0) continue;
                double conf = supCount / (double) antecedentCount;
                double sup = supCount / (double) txns.size();
                if (conf >= minConfidence) rules.add(new Apriori.Rule(antecedent, consequent, sup, conf, supCount));
            }
        }
        long t1 = System.nanoTime();
        res.frequentItemsets = freq;
        res.rulesEquivalent = rules;
        res.runtimeSeconds = (t1 - t0) / 1e9;
        return res;
    }
    private static void dfs(Set<String> prefix, Set<Integer> prefixTids,
                            List<Map.Entry<String, Set<Integer>>> items,
                            Map<Set<String>, Integer> freq,
                            int minCount) {
        for (int i = 0; i < items.size(); i++) {
            String item = items.get(i).getKey();
            Set<Integer> tids = items.get(i).getValue();
            Set<String> newSet = new LinkedHashSet<>(prefix);
            newSet.add(item);
            Set<Integer> newTids = (prefixTids == null) ? new HashSet<>(tids) : intersect(prefixTids, tids);
            if (newTids.size() >= minCount) {
                freq.put(newSet, newTids.size());
                dfs(newSet, newTids, items.subList(i+1, items.size()), freq, minCount);
            }
        }
    }
    private static Set<Integer> intersect(Set<Integer> a, Set<Integer> b) {
        Set<Integer> r = new HashSet<>(a);
        r.retainAll(b);
        return r;
    }
}
