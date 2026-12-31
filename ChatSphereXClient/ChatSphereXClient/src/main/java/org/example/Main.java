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

public class Main {
    public Main()
    {
        JFrame frame = new JFrame("ChatSphere-Login");

        JTextField usernameField  = new JTextField(20);

        JPasswordField passField  = new JPasswordField(15);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> {

            String username = usernameField.getText();

            String password = new String(passField.getPassword());

            if (username.isBlank() || password.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter username and password.");
                return;
            }

            try {

                // ObjectMapper keeps the JSON valid even if the text contains quotes
                String json = new ObjectMapper().writeValueAsString(
                        Map.of("username", username, "password", password));

                HttpClient client = HttpClient.newHttpClient();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:8080/api/users/login"))
                        .header("Content-Type", "application/json")
                        .timeout(Duration.ofSeconds(10))
                        .POST(HttpRequest.BodyPublishers.ofString(json))
                        .build();

                HttpResponse<String> response = client.send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                System.out.println("Status Code: " + response.statusCode());

                System.out.println("Response Body: " + response.body());

                if (response.statusCode() == 200) {

                    JOptionPane.showMessageDialog(frame, "Login Successful!");

                    frame.dispose();
                    new ChatWindow(username);

                } else {

                    JOptionPane.showMessageDialog(frame, "Login Failed!");

                }

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(frame, "Server Connection Failed!");

                ex.printStackTrace();

            }

        });

        JButton registerButton = new JButton("Register");
        registerButton.addActionListener(e->{
            frame.dispose();

            Register register = new Register();
        });

        UiTheme.primaryButton(loginButton);
        UiTheme.secondaryButton(registerButton);

        JPanel panel = UiTheme.form("Welcome to ChatSphereX",
                new String[]{"Username", "Password"},
                new JTextField[]{usernameField, passField},
                loginButton, registerButton);

        // Enter key logs in
        frame.getRootPane().setDefaultButton(loginButton);

        frame.add(panel);

        frame.setSize(440,380);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null); //open window in center of screen
        frame.setVisible(true);
    }
    public static void main(String[] args)
    {
        new Main();
    }
}