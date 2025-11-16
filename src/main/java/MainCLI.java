
import preprocessing.Cleaner;
import preprocessing.Cleaner.CleanResult;
import algorithms.Apriori;
import algorithms.Eclat;
import algorithms.Closet;
import model.Transaction;

import java.util.*;
import java.nio.file.Paths;

public class MainCLI {
    public static void main(String[] args) {
        String txn = Paths.get("data","sample_transactions.csv").toString();
        String prod = Paths.get("data","products.csv").toString();
        double minSup = 0.2;
        double minConf = 0.5;
        if (args.length >= 1) txn = args[0];
        if (args.length >= 2) prod = args[1];
        if (args.length >= 3) minSup = Double.parseDouble(args[2]);
        if (args.length >= 4) minConf = Double.parseDouble(args[3]);

        CleanResult cr = Cleaner.loadAndClean(txn, prod, true);
        System.out.println("Preprocessing report:");
        System.out.println("Original: " + cr.report.originalTransactions + " Kept: " + cr.report.keptTransactions);

        Apriori.Result apr = Apriori.run(cr.transactions, minSup, minConf);
        System.out.println("Apriori runtime(s): " + apr.runtimeSeconds + " itemsets:" + apr.frequentItemsets.size() + " rules:" + apr.rules.size());

        Eclat.Result ecl = Eclat.run(cr.transactions, minSup, minConf);
        System.out.println("Eclat runtime(s): " + ecl.runtimeSeconds + " itemsets:" + ecl.frequentItemsets.size() + " rules:" + ecl.rulesEquivalent.size());

        Map<Set<String>,Integer> closed = Closet.closedItemsets(apr.frequentItemsets);
        System.out.println("CLOSET closed itemsets: " + closed.size());

        System.out.println("Sample Apriori rules:");
        apr.rules.stream().limit(20).forEach(r -> System.out.println(r));
    }
}
