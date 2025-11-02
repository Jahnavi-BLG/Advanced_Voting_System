package com.voting.main;

import com.voting.service.*;
import com.voting.ui.LoginFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // This is the complete and final main method.
        AuthenticationService authService = new AuthenticationService();
        ElectionService electionService = new ElectionService();
        SwingUtilities.invokeLater(() -> {
            new LoginFrame(authService, electionService).setVisible(true);
        });
    }
}