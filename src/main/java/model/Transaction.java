package model;

import java.util.Set;

public class Transaction {
    private int id;
    private Set<String> items;

    public Transaction(int id, Set<String> items) {
        this.id = id;
        this.items = items;
    }

    public int getId() { return id; }
    public Set<String> getItems() { return items; }
}