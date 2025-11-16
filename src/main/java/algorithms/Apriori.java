package algorithms;

import model.Transaction;
import java.util.*;
import java.util.stream.Collectors;

public class Apriori {

    public static class Result {
        public Map<Set<String>, Integer> frequentItemsets;
        public List<Rule> rules;
        public double runtimeSeconds;
        public int nTransactions;
    }

    public static class Rule {
        public Set<String> antecedent;
        public Set<String> consequent;
        public double support;
        public double confidence;
        public int supportCount;
        public Rule(Set<String> a, Set<String> c, double s, double conf, int sc) {
            antecedent = a; consequent = c; support = s; confidence = conf; supportCount = sc;
        }
        public String toString() { return antecedent + " -> " + consequent + " (conf=" + confidence + ", sup=" + support + ")"; }
    }

    private static int supportCount(List<Transaction> txns, Set<String> itemset) {
        int cnt = 0;
        for (Transaction t : txns) if (t.getItems().containsAll(itemset)) cnt++;
        return cnt;
    }

    public static Result run(List<Transaction> txns, double minSupport, double minConfidence) {
        long t0 = System.nanoTime();
        Result res = new Result();
        res.nTransactions = txns.size();
        int minCount = Math.max(1, (int)Math.ceil(minSupport * txns.size()));

        Map<Set<String>, Integer> frequent = new HashMap<>();

        // 1-item
        Map<String, Integer> counts = new HashMap<>();
        for (Transaction t : txns) {
            for (String it : t.getItems()) counts.put(it, counts.getOrDefault(it, 0) + 1);
        }
        List<Set<String>> L = new ArrayList<>();
        for (Map.Entry<String,Integer> e : counts.entrySet()) {
            if (e.getValue() >= minCount) {
                Set<String> s = new LinkedHashSet<>(); s.add(e.getKey());
                frequent.put(s, e.getValue());
                L.add(s);
            }
        }
        int k = 2;
        while (!L.isEmpty()) {
            Set<Set<String>> candidates = new HashSet<>();
            for (int i = 0; i < L.size(); i++) for (int j = i+1; j < L.size(); j++) {
                Set<String> union = new LinkedHashSet<>(L.get(i));
                union.addAll(L.get(j));
                if (union.size() == k) candidates.add(union);
            }
            List<Set<String>> Lk = new ArrayList<>();
            for (Set<String> c : candidates) {
                int sc = supportCount(txns, c);
                if (sc >= minCount) { frequent.put(c, sc); Lk.add(c); }
            }
            L = Lk; k++;
        }
        // generate rules
        List<Rule> rules = new ArrayList<>();
        for (Map.Entry<Set<String>, Integer> entry : frequent.entrySet()) {
            Set<String> itemset = entry.getKey();
            int supCount = entry.getValue();
            if (itemset.size() < 2) continue;
            List<String> items = new ArrayList<>(itemset);
            int len = items.size();
            // generate all non-empty proper subsets
            for (int mask = 1; mask < (1<<len)-1; mask++) {
                Set<String> antecedent = new LinkedHashSet<>();
                for (int i = 0; i < len; i++) if ((mask & (1<<i)) != 0) antecedent.add(items.get(i));
                Set<String> consequent = new LinkedHashSet<>(itemset); consequent.removeAll(antecedent);
                int antecedentCount = frequent.getOrDefault(antecedent, supportCount(txns, antecedent));
                if (antecedentCount == 0) continue;
                double conf = supCount / (double) antecedentCount;
                double sup = supCount / (double) txns.size();
                if (conf >= minConfidence) {
                    rules.add(new Rule(antecedent, consequent, sup, conf, supCount));
                }
            }
        }
        long t1 = System.nanoTime();
        res.frequentItemsets = frequent;
        res.rules = rules;
        res.runtimeSeconds = (t1 - t0) / 1e9;
        return res;
    }
}
