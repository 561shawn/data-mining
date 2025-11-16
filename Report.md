# Interactive Supermarket Simulation with Association Rule Mining

**Author:** Shawn Paulin  
**Course:** CAI 4002 - Artificial Intelligence

## System Overview
This application simulates supermarket transactions and mines association rules using Apriori, Eclat, and CLOSET (closed itemset extraction). It provides a JavaFX interactive UI and CLI for batch runs.

## Technical Stack
- Language: Java 17
- UI: JavaFX
- Build: Maven
- Key libraries: OpenJFX

## Installation & Run
1. Ensure Java 17+ is installed.
2. From project root:
    - Build: `mvn clean package`
    - Run GUI: `mvn javafx:run -Dmain.class=ui.MainApp`
    - Run CLI: `java -cp target/assignment-data-mining-1.0.0-shaded.jar MainCLI data/sample_transactions.csv data/products.csv 0.2 0.5`

## Data Preprocessing
- Trim whitespace, lowercase tokens
- Remove duplicate items within transactions
- Remove invalid items not in products.csv
- Remove empty and single-item transactions (configurable)
- Report contains counts of removed items, duplicates, and invalid tokens.

## Algorithm Implementations
- **Apriori:** horizontal scan, level-wise candidate generation, rule extraction with min_confidence threshold.
- **Eclat:** vertical TID-sets, depth-first intersection operations for support calculation.
- **CLOSET (naive):** closed itemset extraction by filtering frequent itemsets for closure.

## Performance Results (example)
- Dataset: cleaned sample_transactions.csv (89 transactions after cleaning)
- min_support=0.2, min_confidence=0.5

| Algorithm | Runtime (s) | Itemsets | Rules |
|-----------|------------:|---------:|------:|
| Apriori   | ~0.00       | 11       | 10    |
| Eclat     | ~0.00       | 11       | 10    |
| CLOSET    | ~0.00       | 8 (closed) | -   |

*(Times are small due to dataset size; measure on target environment for assignment.)*

## Example Recommendations (from run)
- `milk -> bread` (conf ≈ 0.76)
- `butter -> bread` (conf ≈ 0.92)
- `eggs -> milk` (conf = 1.0)

## What I used AI for
- Used ChatGPT for design guidance, debugging, and generating the initial Java codebase. All code was reviewed and adapted.

## Known limitations
- CLOSET implementation uses a naive closed-set filter (not full FP-tree CLOSET).
- No persistent storage of user-created manual transactions (can be added).
- Visualizations are basic list views (can be enhanced: charts, network graph).

