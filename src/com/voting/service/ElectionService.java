package com.voting.service;

import com.voting.model.*;
import java.sql.*;
import java.util.*;

public class ElectionService {
    public List<Constituency> getAllConstituencies() {
        List<Constituency> list = new ArrayList<>();
        String sql = "SELECT * FROM constituencies ORDER BY name";
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(new Constituency(rs.getInt("constituency_id"), rs.getString("name")));
        } catch (SQLException e) { e.printStackTrace(); } return list;
    }
    public List<Party> getAllParties() {
        List<Party> list = new ArrayList<>();
        String sql = "SELECT * FROM parties ORDER BY party_name";
        try (Connection c = DatabaseManager.getConnection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(new Party(rs.getInt("party_id"), rs.getString("party_name"), rs.getString("party_symbol")));
        } catch (SQLException e) { e.printStackTrace(); } return list;
    }
    
    // --- THIS METHOD IS NOW CORRECTED ---
    public boolean addCandidate(String id, String name, int cId, int pId) {
        String sql = "INSERT INTO candidates (candidate_id, name, constituency_id, party_id) VALUES (?, ?, ?, ?)";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id); 
            ps.setString(2, name); 
            ps.setInt(3, cId); 
            ps.setInt(4, pId); // Typo fixed here (removed the extra '.')
            ps.executeUpdate(); 
            return true;
        } catch (SQLException e) { 
            // Only print stack trace for unexpected errors, not unique constraint violation
            if (!e.getMessage().contains("Duplicate entry")) { 
                 e.printStackTrace(); 
            }
            return false; 
        }
    }
    
    public List<Candidate> getCandidatesByConstituency(int cId) {
        List<Candidate> list = new ArrayList<>();
        String sql = "SELECT c.candidate_id, c.name, p.party_name, p.party_symbol FROM candidates c JOIN parties p ON c.party_id = p.party_id WHERE c.constituency_id = ?";
        try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, cId); ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String partyInfo = String.format("(%s - %s)", rs.getString("party_name"), rs.getString("party_symbol"));
                list.add(new Candidate(rs.getString("candidate_id"), rs.getString("name"), partyInfo));
            }
        } catch (SQLException e) { e.printStackTrace(); } return list;
    }
    public boolean hasVoted(int vId) { String sql = "SELECT has_voted FROM voters WHERE voter_id = ?"; try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) { ps.setInt(1, vId); ResultSet rs = ps.executeQuery(); if (rs.next()) return rs.getBoolean("has_voted"); } catch (SQLException e) { e.printStackTrace(); } return true; }
    public boolean castVote(int vId, String cId) { String voteSql = "INSERT INTO votes (voter_id, candidate_id) VALUES (?, ?)"; String voterSql = "UPDATE voters SET has_voted = TRUE WHERE voter_id = ?"; Connection conn = null; try { conn = DatabaseManager.getConnection(); conn.setAutoCommit(false); try (PreparedStatement ps = conn.prepareStatement(voteSql)) { ps.setInt(1, vId); ps.setString(2, cId); ps.executeUpdate(); } try (PreparedStatement ps = conn.prepareStatement(voterSql)) { ps.setInt(1, vId); ps.executeUpdate(); } conn.commit(); return true; } catch (SQLException e) { if (conn != null) try { conn.rollback(); } catch (SQLException ex) {} return false; } finally { if (conn != null) try { conn.close(); } catch (SQLException e) {} } }
    public boolean isVotingOpen() { String sql = "SELECT is_voting_open FROM global_election_status WHERE status_id = 1"; try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) { ResultSet rs = ps.executeQuery(); if (rs.next()) return rs.getBoolean("is_voting_open"); } catch (SQLException e) { e.printStackTrace(); } return false; }
    public String getResults(int cId) { String sql = "SELECT cand.name, p.party_name, cand.vote_count FROM candidates cand JOIN parties p ON cand.party_id = p.party_id WHERE cand.constituency_id = ? ORDER BY cand.vote_count DESC"; StringBuilder sb = new StringBuilder(); try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) { ps.setInt(1, cId); ResultSet rs = ps.executeQuery(); while (rs.next()) sb.append(String.format("%s (%s): %d votes\n", rs.getString("name"), rs.getString("party_name"), rs.getInt("vote_count"))); } catch (SQLException e) { e.printStackTrace(); } return sb.length() > 0 ? sb.toString() : "No candidates found."; }
    public String publishResults(int cId) { String checkSql = "SELECT SUM(vote_count) as total FROM candidates WHERE constituency_id = ?"; try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(checkSql)) { ps.setInt(1, cId); ResultSet rs = ps.executeQuery(); if (rs.next() && rs.getInt("total") == 0) return "No votes have been cast. Cannot publish."; } catch (SQLException e) { return "DB Error"; } String publishSql = "UPDATE constituencies SET results_published = TRUE WHERE constituency_id = ?"; String closeVotingSql = "UPDATE global_election_status SET is_voting_open = FALSE WHERE status_id = 1"; try (Connection c = DatabaseManager.getConnection()) { try (PreparedStatement ps = c.prepareStatement(publishSql)) { ps.setInt(1, cId); ps.executeUpdate(); } try (PreparedStatement ps = c.prepareStatement(closeVotingSql)) { ps.executeUpdate(); } } catch (SQLException e) { e.printStackTrace(); return "Failed to publish."; } return "Results published and voting is now CLOSED."; }
    public boolean areResultsPublished(int cId) { String sql = "SELECT results_published FROM constituencies WHERE constituency_id = ?"; try (Connection c = DatabaseManager.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) { ps.setInt(1, cId); ResultSet rs = ps.executeQuery(); if (rs.next()) return rs.getBoolean("results_published"); } catch (SQLException e) { e.printStackTrace(); } return false; }
    public String reconductElections() { Connection conn = null; try { conn = DatabaseManager.getConnection(); conn.setAutoCommit(false); Statement s = conn.createStatement(); s.executeUpdate("DELETE FROM votes"); s.executeUpdate("DELETE FROM candidates"); s.executeUpdate("DELETE FROM voters"); s.executeUpdate("ALTER TABLE votes AUTO_INCREMENT = 1"); s.executeUpdate("ALTER TABLE voters AUTO_INCREMENT = 1"); s.executeUpdate("UPDATE global_election_status SET is_voting_open = TRUE WHERE status_id = 1"); s.executeUpdate("UPDATE constituencies SET results_published = FALSE"); conn.commit(); return "SUCCESS: All votes, candidates, and voters have been deleted. The election is open again."; } catch (SQLException e) { if (conn != null) try { conn.rollback(); } catch (SQLException ex) {} e.printStackTrace(); return "ERROR: Could not reset election data."; } finally { if (conn != null) try { conn.close(); } catch (SQLException e) {} } }
}