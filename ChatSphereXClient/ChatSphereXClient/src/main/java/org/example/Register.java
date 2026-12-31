package org.example;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
public class Register {

    public Register() {

        JFrame frame = new JFrame("ChatSphereX - Register");


        JTextField usernameField = new JTextField(15);
        JTextField emailField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);

        JButton registerButton = new JButton("Register");

        JButton backButton = new JButton("Back to Login");

        registerButton.addActionListener(e -> {

            String username = usernameField.getText();
            String email = emailField.getText();
            String password = new String(passwordField.getPassword());

            if (username.isBlank() || email.isBlank() || password.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill in all fields.");
                return;
            }

            try {

                String json = new ObjectMapper().writeValueAsString(
                        Map.of("username", username, "email", email, "password", password));

                HttpClient client = HttpClient.newHttpClient();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:8080/api/users/register"))
                        .header("Content-Type", "application/json")
                        .timeout(Duration.ofSeconds(10))
                        .POST(HttpRequest.BodyPublishers.ofString(json))
                        .build();

                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                System.out.println("Status: " + response.statusCode());
                System.out.println("Response: " + response.body());

                if (response.statusCode() == 200 || response.statusCode() == 201) {

                    JOptionPane.showMessageDialog(frame, "Registration Successful!");

                    frame.dispose();
                    new Main();

                } else {

                    JOptionPane.showMessageDialog(frame, "Registration Failed!");

                }

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(frame, "Server Connection Failed!");
                ex.printStackTrace();

            }

        });

        backButton.addActionListener(e->{
            frame.dispose();
            new Main();
        });
        UiTheme.primaryButton(registerButton);
        UiTheme.secondaryButton(backButton);

        JPanel panel = UiTheme.form("Create Account",
                new String[]{"Username", "Email", "Password"},
                new JTextField[]{usernameField, emailField, passwordField},
                registerButton, backButton);

        frame.add(panel, BorderLayout.CENTER);
        frame.getRootPane().setDefaultButton(registerButton);

        frame.setSize(440, 430);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}