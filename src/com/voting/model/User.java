package com.voting.model;

public class User {
    public enum Role { ADMIN, VOTER }
    private int id; private String username; private Role role; private int constituencyId;
    public User(int id, String username, int constituencyId) { this.id = id; this.username = username; this.constituencyId = constituencyId; this.role = Role.VOTER; }
    public User(String username) { this.username = username; this.role = Role.ADMIN; }
    public int getId() { return id; }
    public String getUsername() { return username; }
    public Role getRole() { return role; }
    public int getConstituencyId() { return constituencyId; }
}