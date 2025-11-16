package ui;

import javafx.application.Application;
import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import preprocessing.Cleaner;
import preprocessing.Cleaner.CleanResult;
import preprocessing.Cleaner.Report;
import algorithms.Apriori;
import algorithms.Eclat;
import algorithms.Closet;
import model.Transaction;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

public class MainApp extends Application {

    private File currentTxnFile;
    private File productFile;
    private List<Transaction> currentTxns;
    private Report lastReport;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Supermarket Association Mining");

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        HBox top = new HBox(10);
        Button btnLoadTx = new Button("Load transactions CSV");
        Button btnLoadProducts = new Button("Load products CSV");
        Label lblFiles = new Label("No files loaded");
        top.getChildren().addAll(btnLoadTx, btnLoadProducts, lblFiles);

        GridPane controls = new GridPane();
        controls.setHgap(10);
        controls.setVgap(10);
        controls.setPadding(new Insets(10));
        Label lblMinSup = new Label("Min Support:");
        Slider sMinSup = new Slider(0.01, 1.0, 0.2);
        sMinSup.setShowTickLabels(true);
        sMinSup.setMajorTickUnit(0.1);
        Label lblMinConf = new Label("Min Confidence:");
        Slider sMinConf = new Slider(0.01, 1.0, 0.5);
        Button btnRun = new Button("Run Analysis");

        controls.add(lblMinSup, 0, 0);
        controls.add(sMinSup, 1, 0);
        controls.add(lblMinConf, 0, 1);
        controls.add(sMinConf, 1, 1);
        controls.add(btnRun, 1, 2);

        HBox reportBox = new HBox(10);
        TextArea taReport = new TextArea();
        taReport.setPrefRowCount(10);
        taReport.setEditable(false);
        reportBox.getChildren().add(taReport);

        HBox resultsBox = new HBox(10);
        ListView<String> lvRules = new ListView<>();
        lvRules.setPrefWidth(500);
        VBox rightPanel = new VBox(10);
        rightPanel.setPrefWidth(350);
        ComboBox<String> cbProducts = new ComboBox<>();
        cbProducts.setPromptText("Select product to query");
        ListView<String> lvRecs = new ListView<>();
        rightPanel.getChildren().addAll(new Label("Query Product"), cbProducts, new Label("Recommendations"), lvRecs);

        resultsBox.getChildren().addAll(lvRules, rightPanel);

        root.getChildren().addAll(top, controls, new Label("Preprocessing Report:"), reportBox, new Label("Rules"), resultsBox);

        btnLoadTx.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Open transactions CSV");
            File sel = fc.showOpenDialog(stage);
            if (sel != null) { currentTxnFile = sel; lblFiles.setText("TXN: " + sel.getName() + (productFile!=null ? " | PROD: " + productFile.getName() : "")); }
        });
        btnLoadProducts.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Open products CSV");
            File sel = fc.showOpenDialog(stage);
            if (sel != null) { productFile = sel; lblFiles.setText((currentTxnFile!=null? "TXN: "+currentTxnFile.getName()+" | ":"") + "PROD: "+sel.getName()); }
        });

        btnRun.setOnAction(ev -> {
            if (currentTxnFile == null || productFile == null) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Please load both transactions and products CSV files.", ButtonType.OK);
                a.showAndWait();
                return;
            }
            double minSup = sMinSup.getValue();
            double minConf = sMinConf.getValue();
            CleanResult cr = Cleaner.loadAndClean(currentTxnFile.getAbsolutePath(), productFile.getAbsolutePath(), true);
            currentTxns = cr.transactions;
            lastReport = cr.report;
            taReport.setText(buildReportText(cr.report));

            // Run Apriori
            Apriori.Result apr = Apriori.run(currentTxns, minSup, minConf);
            Eclat.Result ecl = Eclat.run(currentTxns, minSup, minConf);
            Map<Set<String>,Integer> closed = Closet.closedItemsets(apr.frequentItemsets);

            List<String> ruleStrings = new ArrayList<>();
            for (Apriori.Rule r : apr.rules) ruleStrings.add(r.toString());
            lvRules.setItems(FXCollections.observableArrayList(ruleStrings));

            // populate product combobox
            Map<String, String> products = Cleaner.loadProducts(productFile.getAbsolutePath()).keySet().stream().collect(Collectors.toMap(k->k,k->k));
            List<String> pList = new ArrayList<>(products.keySet());
            Collections.sort(pList);
            cbProducts.setItems(FXCollections.observableArrayList(pList));

            // when product selected => show recommendations
            cbProducts.setOnAction(ae -> {
                String sel = cbProducts.getValue();
                List<String> recs = apr.rules.stream()
                        .filter(r -> r.antecedent.contains(sel))
                        .sorted((r1,r2) -> Double.compare(r2.confidence, r1.confidence))
                        .map(r -> r.consequent + " (conf=" + String.format("%.2f", r.confidence) + ", sup=" + String.format("%.3f", r.support) + ")")
                        .collect(Collectors.toList());
                lvRecs.setItems(FXCollections.observableArrayList(recs));
            });

            // show small runtime table
            String runt = String.format("Transactions kept: %d\nApriori runtime: %.4fs (itemsets=%d, rules=%d)\nEclat runtime: %.4fs (itemsets=%d, rules=%d)\nCLOSET (closed itemsets): %d\n",
                    currentTxns.size(),
                    apr.runtimeSeconds, apr.frequentItemsets.size(), apr.rules.size(),
                    ecl.runtimeSeconds, ecl.frequentItemsets.size(), ecl.rulesEquivalent.size(),
                    closed.size());
            taReport.appendText("\n\nAlgorithm runtimes & counts:\n" + runt);
        });

        Scene scene = new Scene(root, 1000, 700);
        stage.setScene(scene);
        stage.show();
    }

    private String buildReportText(Report r) {
        StringBuilder sb = new StringBuilder();
        sb.append("Original transactions: ").append(r.originalTransactions).append("\n");
        sb.append("Kept transactions: ").append(r.keptTransactions).append("\n");
        sb.append("Removed (empty/singletons): ").append(r.removedEmptyTransactions).append("\n");
        sb.append("Duplicate item instances removed: ").append(r.duplicateItemInstances).append("\n");
        sb.append("Invalid item instances removed: ").append(r.invalidItemInstances).append("\n");
        if (!r.invalidItemsDetail.isEmpty()) {
            sb.append("\nInvalid items detail (first 10):\n");
            r.invalidItemsDetail.stream().limit(10).forEach(m -> sb.append(m).append("\n"));
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
