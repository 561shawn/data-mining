package preprocessing;

import java.io.*;
import java.util.*;
import model.Transaction;
import model.Product;

public class Cleaner {

    public static class Report {
        public int originalTransactions = 0;
        public int keptTransactions = 0;
        public int removedEmptyTransactions = 0;
        public int invalidItemInstances = 0;
        public int duplicateItemInstances = 0;
        public List<Integer> emptyTransactionIds = new ArrayList<>();
        public List<Map<String,Object>> invalidItemsDetail = new ArrayList<>();
    }

    public static Map<String, Product> loadProducts(String path) {
        Map<String, Product> map = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] p = line.split(",");
                if (p.length < 3) continue;
                int id = Integer.parseInt(p[0].trim());
                String name = p[1].trim().toLowerCase();
                String category = p[2].trim();
                map.put(name, new Product(id, name, category));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }

    public static class CleanResult {
        public List<Transaction> transactions;
        public Report report;
        public CleanResult(List<Transaction> t, Report r) { transactions = t; report = r; }
    }

    public static CleanResult loadAndClean(String path, String productPath, boolean removeSingletons) {
        Map<String, Product> validProducts = loadProducts(productPath);
        List<Transaction> cleaned = new ArrayList<>();
        Report report = new Report();

        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            String header = br.readLine(); // skip header
            int lineNo = 1;
            while ((line = br.readLine()) != null) {
                lineNo++;
                report.originalTransactions++;
                String[] parts = line.split(",", 2);
                int id;
                try {
                    id = Integer.parseInt(parts[0].trim());
                } catch (Exception ex) {
                    id = report.originalTransactions;
                }
                String itemsRaw = parts.length > 1 ? parts[1].replace("\"", "") : "";

                if (itemsRaw.trim().isEmpty()) {
                    report.removedEmptyTransactions++;
                    report.emptyTransactionIds.add(id);
                    continue;
                }

                String[] tokens = itemsRaw.split(",");
                Set<String> seen = new LinkedHashSet<>();
                for (String token : tokens) {
                    String item = token.trim().toLowerCase();
                    if (item.isEmpty()) continue;
                    if (seen.contains(item)) {
                        report.duplicateItemInstances++;
                        continue;
                    }
                    seen.add(item);
                }

                List<String> valid = new ArrayList<>();
                for (String tkn : seen) {
                    if (!validProducts.containsKey(tkn)) {
                        report.invalidItemInstances++;
                        Map<String,Object> detail = new HashMap<>();
                        detail.put("transaction_id", id);
                        detail.put("item", tkn);
                        report.invalidItemsDetail.add(detail);
                        continue;
                    }
                    valid.add(tkn);
                }

                if (valid.isEmpty()) {
                    report.removedEmptyTransactions++;
                    report.emptyTransactionIds.add(id);
                    continue;
                }
                if (removeSingletons && valid.size() == 1) {
                    continue;
                }
                cleaned.add(new Transaction(id, new LinkedHashSet<>(valid)));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        report.keptTransactions = cleaned.size();
        return new CleanResult(cleaned, report);
    }
}
