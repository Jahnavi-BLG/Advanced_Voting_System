package com.voting.ui;

import com.voting.model.*;
import com.voting.service.*;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AdminFrame extends JFrame {
    private final AuthenticationService authService; private final ElectionService electionService;
    private JComboBox<Constituency> addCandConstBox, resultsConstBox;
    private JComboBox<Party> partyBox;
    private JTextField candidateNameField, candidateIdField; private JTextArea resultsArea;

    public AdminFrame(AuthenticationService authS, ElectionService electionS) {
        this.authService = authS; this.electionService = electionS;
        setTitle("Admin Dashboard"); setSize(850, 500); setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setLocationRelativeTo(null); setLayout(new BorderLayout(10, 10));

        // --- Data Loading ---
        List<Constituency> constituencies = electionService.getAllConstituencies();
        List<Party> parties = electionService.getAllParties();
        addCandConstBox = new JComboBox<>(constituencies.toArray(new Constituency[0]));
        resultsConstBox = new JComboBox<>(constituencies.toArray(new Constituency[0]));
        partyBox = new JComboBox<>(parties.toArray(new Party[0]));

        // --- Left Panel (Add Candidate) ---
        JPanel leftPanel = new JPanel(); leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS)); leftPanel.setBorder(BorderFactory.createTitledBorder("Manage Candidates"));
        candidateNameField = new JTextField(15); candidateIdField = new JTextField(15); JButton addCandidateBtn = new JButton("Add Candidate");
        leftPanel.add(new JLabel("Select Constituency:")); leftPanel.add(addCandConstBox);
        leftPanel.add(new JLabel("Select Party:")); leftPanel.add(partyBox);
        leftPanel.add(new JLabel("Candidate Name:")); leftPanel.add(candidateNameField);
        leftPanel.add(new JLabel("Candidate ID:")); leftPanel.add(candidateIdField); leftPanel.add(addCandidateBtn);

        // --- Right Panel (Results) ---
        JPanel rightPanel = new JPanel(new BorderLayout()); rightPanel.setBorder(BorderFactory.createTitledBorder("View & Publish Results"));
        resultsArea = new JTextArea(); resultsArea.setEditable(false);
        JButton viewResultsBtn = new JButton("View Live Results");
        JButton publishBtn = new JButton("Publish Final Results"); publishBtn.setBackground(new Color(220, 20, 60)); publishBtn.setForeground(Color.WHITE);
        JPanel topResultsPanel = new JPanel(); topResultsPanel.add(resultsConstBox); topResultsPanel.add(viewResultsBtn); topResultsPanel.add(publishBtn);
        rightPanel.add(topResultsPanel, BorderLayout.NORTH); rightPanel.add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        // --- Bottom Panel (Controls) ---
        JButton reconductBtn = new JButton("Reconduct Elections (Reset Data)"); // RENAMED for clarity
        reconductBtn.setBackground(new Color(234, 179, 8)); // Yellow/Orange
        JButton logoutBtn = new JButton("Logout");
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT)); bottomPanel.add(reconductBtn); bottomPanel.add(logoutBtn);

        add(leftPanel, BorderLayout.WEST); add(rightPanel, BorderLayout.CENTER); add(bottomPanel, BorderLayout.SOUTH);

        // --- Action Listeners ---
        addCandidateBtn.addActionListener(e -> addCandidate());
        viewResultsBtn.addActionListener(e -> viewResults());
        publishBtn.addActionListener(e -> publishResults());
        reconductBtn.addActionListener(e -> reconductElections()); // --- NEW LISTENER ---
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame(authService, electionService).setVisible(true); });
    }
    
    private void addCandidate() {
        Constituency c = (Constituency) addCandConstBox.getSelectedItem();
        Party p = (Party) partyBox.getSelectedItem();
        String name = candidateNameField.getText().trim(); String id = candidateIdField.getText().trim();
        if (c == null || p == null || name.isEmpty() || id.isEmpty()) { JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        if (electionService.addCandidate(id, name, c.getId(), p.getId())) { JOptionPane.showMessageDialog(this, "Candidate added.", "Success", JOptionPane.INFORMATION_MESSAGE); } else { JOptionPane.showMessageDialog(this, "Error: A candidate from this party already exists in this constituency.", "Duplicate Entry", JOptionPane.ERROR_MESSAGE); }
    }
    
    private void viewResults() {
        Constituency c = (Constituency) resultsConstBox.getSelectedItem();
        if (c == null) return;
        resultsArea.setText(electionService.getResults(c.getId()));
    }
    
    private void publishResults() {
        Constituency c = (Constituency) resultsConstBox.getSelectedItem();
        if (c == null) return;
        int choice = JOptionPane.showConfirmDialog(this, "This will publish results for " + c.getName() + " and CLOSE voting for everyone. Are you sure?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            String result = electionService.publishResults(c.getId());
            JOptionPane.showMessageDialog(this, result, "Status", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    // --- THIS METHOD NOW RESETS THE DATA AND RELOADS THE LOGIN FRAME ---
    private void reconductElections() {
        int choice = JOptionPane.showConfirmDialog(this, "WARNING: This will delete ALL votes, candidates, and voters.\nThe system will be reset. Are you sure?", "Confirm Full Reset", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            String confirmText = JOptionPane.showInputDialog(this, "This is irreversible. Type password to confirm.", "Final Confirmation", JOptionPane.WARNING_MESSAGE);
            if (confirmText != null && confirmText.equals("admin123")) {
                String result = electionService.reconductElections();
                JOptionPane.showMessageDialog(this, result, "Status", JOptionPane.INFORMATION_MESSAGE);
                // CRITICAL: Dispose this window and open a new LoginFrame.
                // This forces the LoginFrame to re-check the election status,
                // which will re-enable the "Sign Up" button.
                dispose(); 
                new LoginFrame(authService, electionService).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Reset cancelled.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
}