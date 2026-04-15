package com.exam;

import javafx.application.Application;
import javafx.scene.*;
import javafx.stage.*;
import javafx.application.Platform;
import java.io.*;

public class Main extends Application {
    private static Stage window;

    @Override
    public void start(Stage primaryStage) {
        window = primaryStage;
        window.setTitle("Skill Based Online Examination System");

        window.setOnCloseRequest(event -> {
            System.out.println("Closing App.");
            try {
                File file = new File("D:\\JavaProject\\exam-frontend\\stop_proctor.txt");
                file.createNewFile();
            } catch (Exception e) {
                System.out.println("Failed to create stop file.");
            }

            Platform.exit();
            System.exit(0);
        });

        showLoginScreen();
        window.show();
    }

    public static void showLoginScreen() {
        window.setScene(new Scene(new LoginScreen().getView(), 800, 600));
    }

    public static void showAdminLoginScreen() {
        AdminLoginScreen adminScreen = new AdminLoginScreen();
        window.setScene(new Scene(adminScreen.getView(), 800, 600));
    }

    public static void showAdminDashboard() {
        window.setScene(new Scene(new AdminDashboard().getView(), 1000, 600));
        window.setTitle("Admin Dashboard - Skill Based Examination System");
    }

    public static void showDashboardScreen() {
        window.setScene(new Scene(new DashboardScreen().getView(), 800, 600));
    }

    public static void showExamScreen() {
        window.setScene(new Scene(new ExamScreen().getView(), 800, 600));
    }

    public static void showResultScreen(ResultScreen.ResultData result) {
        window.setScene(new Scene(new ResultScreen(result).getView(), 800, 600));
    }

    public static void main(String[] args) {
        launch(args);
    }
}