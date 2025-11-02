package com.voting.ui;

import com.voting.model.*;
import com.voting.service.*;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class VoterFrame extends JFrame {
    private final AuthenticationService authService; private final ElectionService electionService; private final User user;
    private ButtonGroup candidateGroup; private JButton voteButton;

    public VoterFrame(AuthenticationService authS, ElectionService electionS, User user) {
        this.authService = authS; this.electionService = electionS; this.user = user;
        setTitle("Voter Dashboard - Welcome " + user.getUsername()); setSize(500, 450); setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setLocationRelativeTo(null);
        if (electionService.hasVoted(user.getId())) { showVotedMessage(); } else { setupVotingPanel(); }
    }
    private void setupVotingPanel() {
        setLayout(new BorderLayout(10, 10));
        JPanel candidatesPanel = new JPanel(); candidatesPanel.setLayout(new BoxLayout(candidatesPanel, BoxLayout.Y_AXIS));
        List<Constituency> consts = electionService.getAllConstituencies();
        String myConstName = consts.stream().filter(c -> c.getId() == user.getConstituencyId()).findFirst().map(Constituency::getName).orElse("Unknown");
        candidatesPanel.setBorder(BorderFactory.createTitledBorder("Candidates for your registered constituency: " + myConstName));
        candidateGroup = new ButtonGroup();
        List<Candidate> candidates = electionService.getCandidatesByConstituency(user.getConstituencyId());
        if (candidates.isEmpty()) { candidatesPanel.add(new JLabel("No candidates registered for this constituency yet.")); } else {
            for (Candidate candidate : candidates) {
                JRadioButton rb = new JRadioButton(candidate.toString()); rb.setActionCommand(candidate.getId());
                candidateGroup.add(rb); candidatesPanel.add(rb);
            }
        }
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        voteButton = new JButton("Submit Vote"); JButton logoutButton = new JButton("Logout");
        southPanel.add(voteButton); southPanel.add(logoutButton);
        add(new JScrollPane(candidatesPanel), BorderLayout.CENTER); add(southPanel, BorderLayout.SOUTH);
        voteButton.addActionListener(e -> performVote());
        logoutButton.addActionListener(e -> { dispose(); new LoginFrame(authService, electionService).setVisible(true); });
    }
    private void performVote() {
        if (candidateGroup.getSelection() == null) { JOptionPane.showMessageDialog(this, "Please select a candidate.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        String candidateId = candidateGroup.getSelection().getActionCommand();
        if (electionService.castVote(user.getId(), candidateId)) {
            JOptionPane.showMessageDialog(this, "Your vote has been recorded!", "Success", JOptionPane.INFORMATION_MESSAGE);
            voteButton.setEnabled(false);
        } else { JOptionPane.showMessageDialog(this, "Could not record vote due to an error.", "Error", JOptionPane.ERROR_MESSAGE); }
    }
    private void showVotedMessage() {
        JLabel messageLabel = new JLabel("Thank you. You have already cast your vote.", SwingConstants.CENTER);
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> { dispose(); new LoginFrame(authService, electionService).setVisible(true); });
        JPanel panel = new JPanel(new BorderLayout()); panel.add(messageLabel, BorderLayout.CENTER); panel.add(logoutButton, BorderLayout.SOUTH);
        add(panel);
    }
}