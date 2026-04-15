package com.exam;

import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.concurrent.CompletableFuture;

public class LoginScreen {
    private VBox view;

    public LoginScreen() {
        view = new VBox(15);
        view.setAlignment(Pos.CENTER);
        view.setPadding(new Insets(40));

        Label title = new Label("Student Login");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TextField emailFld = new TextField();
        emailFld.setPromptText("Email");

        PasswordField passFld = new PasswordField();
        passFld.setPromptText("Password");

        Label errLbl = new Label();
        errLbl.setStyle("-fx-text-fill: red;");

        // Login button
        Button loginBtn = new Button("Login");
        loginBtn.setStyle("-fx-background-color: blue; -fx-text-fill: white; -fx-font-weight: bold;");

        Hyperlink adminLnk = new Hyperlink("Admin Login");
        adminLnk.setOnAction(e -> Main.showAdminLoginScreen());

        loginBtn.setOnAction(e -> {
            String email = emailFld.getText();
            String pass = passFld.getText();

            loginBtn.setDisable(true);
            errLbl.setStyle("-fx-text-fill: black;");
            errLbl.setText("Connecting to server...");

            CompletableFuture.runAsync(() -> {
                try {
                    String regNo = ApiService.login(email, pass);

                    Platform.runLater(() -> {
                        if (regNo != null && !regNo.isEmpty()) {
                            UserSession.setSession(email, regNo);
                            Main.showDashboardScreen();
                        } else {
                            errLbl.setStyle("-fx-text-fill: red;");
                            errLbl.setText("Invalid credentials.");
                            loginBtn.setDisable(false);
                        }
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        errLbl.setStyle("-fx-text-fill: red;");
                        errLbl.setText("Error connecting to server.");
                        loginBtn.setDisable(false);
                    });
                }
            });
        });

        view.getChildren().addAll(title, emailFld, passFld, loginBtn, errLbl, adminLnk);
    }

    public VBox getView() {
        return view;
    }
}
