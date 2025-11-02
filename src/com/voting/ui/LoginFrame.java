package com.voting.ui;

import com.voting.model.*;
import com.voting.service.*;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class LoginFrame extends JFrame {
    private final AuthenticationService authService; private final ElectionService electionService;
    private JTextField usernameField; private JPasswordField passwordField;
    private JButton loginButton, registerButton, resultsButton; // resultsButton is BACK

    public LoginFrame(AuthenticationService authS, ElectionService electionS) {
        this.authService = authS; this.electionService = electionS;
        setTitle("Voting System Login"); setSize(450, 250); setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setLocationRelativeTo(null);
        JPanel mainPanel = new JPanel(new GridBagLayout()); GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0; gbc.gridy = 0; mainPanel.add(new JLabel("Username:"), gbc); gbc.gridx = 1; usernameField = new JTextField(15); mainPanel.add(usernameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; mainPanel.add(new JLabel("Password:"), gbc); gbc.gridx = 1; passwordField = new JPasswordField(15); mainPanel.add(passwordField, gbc);
        
        // --- UPDATED: 'resultsButton' is ADDED BACK ---
        JPanel buttonPanel = new JPanel(new FlowLayout());
        loginButton = new JButton("Login");
        registerButton = new JButton("Sign Up as Voter");
        resultsButton = new JButton("See Election Results"); // IT IS HERE
        
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(resultsButton); // IT IS ADDED
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; mainPanel.add(buttonPanel, gbc); add(mainPanel);
        
        loginButton.addActionListener(e -> performLogin());
        registerButton.addActionListener(e -> new RegisterFrame(authService, electionService).setVisible(true));
        resultsButton.addActionListener(e -> seeResults()); // LISTENER IS ADDED
        
        checkElectionStatus();
    }
    
    /**
     * UPDATED: This logic is now correct. It enables OR disables the button
     * every time the login frame is loaded.
     */
    private void checkElectionStatus() {
        if (electionService.isVotingOpen()) {
            registerButton.setEnabled(true);
            registerButton.setToolTipText("New voters can sign up here.");
            setTitle("Voting System Login");
        } else {
            registerButton.setEnabled(false);
            registerButton.setToolTipText("Registration is closed as the election has ended.");
            setTitle("Voting System (ELECTION CLOSED)");
        }
    }
    
    private void performLogin() {
        String u = usernameField.getText().trim(); String p = new String(passwordField.getPassword());
        User user = authService.login(u, p);
        if (user != null) {
            if (user.getRole() == User.Role.VOTER && !electionService.isVotingOpen()) { JOptionPane.showMessageDialog(this, "Login failed. The election is closed.", "Election Closed", JOptionPane.ERROR_MESSAGE); return; }
            dispose();
            if (user.getRole() == User.Role.ADMIN) new AdminFrame(authService, electionService).setVisible(true);
            else new VoterFrame(authService, electionService, user).setVisible(true);
        } else { JOptionPane.showMessageDialog(this, "Invalid credentials.", "Login Failed", JOptionPane.ERROR_MESSAGE); }
    }
    
    // --- 'seeResults()' method is ADDED BACK ---
    private void seeResults() {
        List<Constituency> consts = electionService.getAllConstituencies();
        if (consts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No constituencies found. Admin must set up the election.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Constituency c = (Constituency) JOptionPane.showInputDialog(this, "Select a constituency:", "View Results", JOptionPane.QUESTION_MESSAGE, null, consts.toArray(), consts.get(0));
        if (c != null) {
            if (electionService.areResultsPublished(c.getId())) {
                JOptionPane.showMessageDialog(this, electionService.getResults(c.getId()), "Official Results for " + c.getName(), JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Results for " + c.getName() + " are not yet published.", "Not Available", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}