package com.renosmart.view;

import com.renosmart.model.Contractor;
import com.renosmart.model.Homeowner;
import com.renosmart.model.User;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);

    public MainFrame() {
        setTitle("RenoSmart - Intelligent Home Renovation Cost Estimation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 700);
        setLocationRelativeTo(null);

        LoginPanel loginPanel = new LoginPanel(this::handleAuthenticatedUser);
        contentCards.add(loginPanel, "LOGIN");

        add(contentCards);
        cardLayout.show(contentCards, "LOGIN");
    }

    private void handleAuthenticatedUser(User user) {
        if (user instanceof Homeowner homeowner) {
            HomeownerWorkflowPanel homeownerPanel = new HomeownerWorkflowPanel(homeowner, this::showLogin);
            contentCards.add(homeownerPanel, "HOMEOWNER");
            cardLayout.show(contentCards, "HOMEOWNER");
        } else if (user instanceof Contractor contractor) {
            ContractorWorkflowPanel contractorPanel = new ContractorWorkflowPanel(contractor, this::showLogin);
            contentCards.add(contractorPanel, "CONTRACTOR");
            cardLayout.show(contentCards, "CONTRACTOR");
        }
    }

    public void showLogin() {
        cardLayout.show(contentCards, "LOGIN");
    }
}