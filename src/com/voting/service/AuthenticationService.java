package com.voting.service;

import com.voting.model.User;
import java.sql.*;
import java.time.LocalDate;
import java.time.Period;

public class AuthenticationService {
    public boolean registerVoter(String u, String p, LocalDate dob, int cId) {
        if (Period.between(dob, LocalDate.now()).getYears() < 18) return false;
        String sql = "INSERT INTO voters (username, password, dob, constituency_id) VALUES (?, ?, ?, ?)";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u); ps.setString(2, p); ps.setDate(3, Date.valueOf(dob)); ps.setInt(4, cId);
            ps.executeUpdate(); return true;
        } catch (SQLException e) { return false; }
    }
    public User login(String u, String p) {
        String adminSql = "SELECT * FROM admins WHERE admin_username = ? AND admin_password = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(adminSql)) {
            ps.setString(1, u); ps.setString(2, p);
            if (ps.executeQuery().next()) return new User(u);
        } catch (SQLException e) { e.printStackTrace(); }
        String voterSql = "SELECT voter_id, constituency_id FROM voters WHERE username = ? AND password = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(voterSql)) {
            ps.setString(1, u); ps.setString(2, p);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new User(rs.getInt("voter_id"), u, rs.getInt("constituency_id"));
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
}