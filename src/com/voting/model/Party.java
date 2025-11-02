package com.voting.model;

public class Party {
    private int id; private String name; private String symbol;
    public Party(int id, String name, String symbol) { this.id = id; this.name = name; this.symbol = symbol; }
    public int getId() { return id; }
    public String getName() { return name; }
    @Override public String toString() { return name + " (" + symbol + ")"; }
}