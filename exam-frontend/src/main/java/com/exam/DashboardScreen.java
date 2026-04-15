package com.exam;

import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class DashboardScreen {
    private VBox view;

    public DashboardScreen() {
        view = new VBox(20);
        view.setAlignment(Pos.CENTER);

        Label welcomeLbl = new Label("Welcome, " + UserSession.getLoggedInEmail());
        welcomeLbl.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        // Start button
        Button startBtn = new Button("Start Exam");
        startBtn.setStyle(
                "-fx-background-color: green; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 10 20;");
        startBtn.setOnAction(e -> Main.showExamScreen());

        // Logout button
        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: red; -fx-border-color: red; -fx-border-radius: 5;");
        logoutBtn.setOnAction(e -> {
            UserSession.clearSession(); 
            Main.showLoginScreen();
        });

        view.getChildren().addAll(welcomeLbl, startBtn, logoutBtn);
    }

    public VBox getView() {
        return view;
    }
}
