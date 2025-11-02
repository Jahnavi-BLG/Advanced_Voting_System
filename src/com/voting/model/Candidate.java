package com.voting.model;

public class Candidate {
    private String id, name, partyInfo;
    public Candidate(String id, String name, String partyInfo) { this.id = id; this.name = name; this.partyInfo = partyInfo; }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getPartyInfo() { return partyInfo; }
    @Override public String toString() { return name + " " + partyInfo; }
}