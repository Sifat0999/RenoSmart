package com.renosmart.view;

import com.renosmart.dao.UserDAO;
import com.renosmart.model.User;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class LoginPanel extends JPanel {
    private final JTextField emailField = new JTextField("home@demo.test", 22);
    private final JPasswordField passwordField = new JPasswordField("123456", 22);
    private final JComboBox<String> roleCombo = new JComboBox<>(new String[]{"Homeowner", "Contractor"});
    private final JLabel statusLabel = new JLabel(" ");

    public LoginPanel(Consumer<User> onLoginSuccess) {
        setLayout(new GridBagLayout());
        setBackground(UiTheme.BG_LIGHT);

        JPanel card = UiTheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 14));
        card.setPreferredSize(new Dimension(420, 320));

        card.add(UiTheme.createHeaderBar("RenoSmart - Log In", null), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        roleCombo.addActionListener(e -> {
            String role = (String) roleCombo.getSelectedItem();
            emailField.setText("Contractor".equals(role) ? "staff@demo.test" : "home@demo.test");
            passwordField.setText("123456");
        });

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        form.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        form.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        form.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        form.add(roleCombo, gbc);

        statusLabel.setForeground(UiTheme.DANGER_RED);
        statusLabel.setFont(UiTheme.FONT_BODY);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        form.add(statusLabel, gbc);

        card.add(form, BorderLayout.CENTER);

        JButton loginBtn = UiTheme.createSolidButton("Log In");
        loginBtn.addActionListener(e -> attemptLogin(onLoginSuccess));
        card.add(loginBtn, BorderLayout.SOUTH);

        add(card);
    }

    private void attemptLogin(Consumer<User> onLoginSuccess) {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = ((String) roleCombo.getSelectedItem()).toUpperCase();

        if (email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter both email and password.");
            return;
        }

        try {
            User user = new UserDAO().authenticate(email, password, role);
            if (user == null) {
                statusLabel.setText("Invalid credentials or role mismatch.");
            } else {
                statusLabel.setText(" ");
                onLoginSuccess.accept(user);
            }
        } catch (Exception ex) {
            statusLabel.setText("Database error: " + ex.getMessage());
        }
    }
}