package com.voting.ui;

import com.voting.model.Constituency;
import com.voting.service.*;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class RegisterFrame extends JFrame {
    private final AuthenticationService authService; private final ElectionService electionService;
    private JTextField usernameField, passwordField, dobField; private JComboBox<Constituency> constituencyBox;

    public RegisterFrame(AuthenticationService authS, ElectionService electionS) {
        this.authService = authS; this.electionService = electionS;
        setTitle("Register as a New Voter"); setSize(400, 300); setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); setLocationRelativeTo(null);
        JPanel panel = new JPanel(new GridBagLayout()); GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(5, 5, 5, 5); gbc.fill = GridBagConstraints.HORIZONTAL;
        List<Constituency> constituencies = electionService.getAllConstituencies();
        constituencyBox = new JComboBox<>(constituencies.toArray(new Constituency[0]));
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Username:"), gbc); gbc.gridx = 1; usernameField = new JTextField(15); panel.add(usernameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Password:"), gbc); gbc.gridx = 1; passwordField = new JPasswordField(15); panel.add(passwordField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Date of Birth (YYYY-MM-DD):"), gbc); gbc.gridx = 1; dobField = new JTextField(15); panel.add(dobField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Select Constituency:"), gbc); gbc.gridx = 1; panel.add(constituencyBox, gbc);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; JButton registerButton = new JButton("Register"); panel.add(registerButton, gbc);
        add(panel);
        registerButton.addActionListener(e -> performRegistration());
    }
    private void performRegistration() {
        String u = usernameField.getText().trim(); String p = new String(((JPasswordField)passwordField).getPassword()); String dobText = dobField.getText().trim();
        Constituency c = (Constituency) constituencyBox.getSelectedItem();
        if (u.isEmpty() || p.isEmpty() || dobText.isEmpty() || c == null) { JOptionPane.showMessageDialog(this, "All fields are required.", "Input Error", JOptionPane.ERROR_MESSAGE); return; }
        try {
            LocalDate dob = LocalDate.parse(dobText);
            if (authService.registerVoter(u, p, dob, c.getId())) { JOptionPane.showMessageDialog(this, "Registration successful!", "Success", JOptionPane.INFORMATION_MESSAGE); dispose(); }
            else { JOptionPane.showMessageDialog(this, "Registration failed. User may be under 18 or username already exists.", "Registration Failed", JOptionPane.ERROR_MESSAGE); }
        } catch (DateTimeParseException ex) { JOptionPane.showMessageDialog(this, "Invalid date format. Please use YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE); }
    }
}