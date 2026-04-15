package com.exam;

import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.application.Platform;
import java.util.concurrent.CompletableFuture;

public class AdminLoginScreen {

    private VBox view;

    public AdminLoginScreen() {
        view = new VBox(15);
        view.setAlignment(Pos.CENTER);
        view.setPadding(new Insets(40));

        Label titleLbl = new Label("Administrator Portal");
        titleLbl.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        TextField userFld = new TextField();
        userFld.setPromptText("Admin Username");

        PasswordField passFld = new PasswordField();
        passFld.setPromptText("Admin Password");

        // Login button
        Button loginBtn = new Button("Login");

        Label errLbl = new Label();
        errLbl.setStyle("-fx-text-fill: red;");

        Hyperlink backLnk = new Hyperlink("Back to Student Login");
        backLnk.setOnAction(e -> Main.showLoginScreen());

        loginBtn.setOnAction(e -> {
            String user = userFld.getText();
            String pass = passFld.getText();

            loginBtn.setDisable(true);
            errLbl.setStyle("-fx-text-fill: black;");
            errLbl.setText("Connecting to server...");

            CompletableFuture.runAsync(() -> {
                try {
                    boolean success = ApiService.adminLogin(user, pass);

                    Platform.runLater(() -> {
                        if (success) {
                            System.out.println("Admin Login Success!");
                            Main.showAdminDashboard();
                        } else {
                            errLbl.setStyle("-fx-text-fill: red;");
                            errLbl.setText("Invalid Administrator Credentials.");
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

        view.getChildren().addAll(titleLbl, userFld, passFld, loginBtn, errLbl, backLnk);
    }

    public VBox getView() {
        return view;
    }
}
