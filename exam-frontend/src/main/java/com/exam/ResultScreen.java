package com.exam;

import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.chart.*;

import javafx.scene.control.Label;
import com.google.gson.annotations.SerializedName;

public class ResultScreen {

    private VBox view;

    public static class ResultData {
        public String regNo;
        public int aptitudeScore;
        public int technicalScore;
        public int analyticalSkill;

        public int totalScore;
        public String performance;
        public String weakArea;
        public String strongArea;
        public double confidence;
    }

    public ResultScreen(ResultData data) {

        view = new VBox(12);
        view.setAlignment(Pos.CENTER);
        view.setStyle("-fx-padding: 20;");

        Label title = new Label("Exam Analysis");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        String reg = data.regNo != null ? data.regNo : "N/A";
        String perf = data.performance != null ? data.performance : "N/A";
        String weak = data.weakArea != null ? data.weakArea : "N/A";
        String strong = data.strongArea != null ? data.strongArea : "N/A";

        int total = data.totalScore != 0 ? data.totalScore
                : (data.aptitudeScore + data.technicalScore + data.analyticalSkill);

        Label regLbl = new Label("Reg No: " + reg);
        Label aptLbl = new Label("Aptitude: " + data.aptitudeScore);
        Label techLbl = new Label("Technical: " + data.technicalScore);
        Label anlLbl = new Label("Analytical: " + data.analyticalSkill);
        Label totalLbl = new Label("Total: " + total);

        Label perfLbl = new Label("Performance: " + perf);
        Label weakLbl = new Label("Weak Area: " + weak);
        Label strongLbl = new Label("Strong Area: " + strong);

        Label confLbl = new Label("Confidence: " + data.confidence + "%");

        if (data.confidence >= 80) {
            confLbl.setStyle("-fx-text-fill: green;");
        } else if (data.confidence >= 60) {
            confLbl.setStyle("-fx-text-fill: orange;");
        } else {
            confLbl.setStyle("-fx-text-fill: red;");
        }

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);

        chart.setTitle("Subject-wise Performance");
        xAxis.setLabel("Subjects");
        yAxis.setLabel("Marks");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Scores");

        series.getData().add(new XYChart.Data<>("Aptitude", data.aptitudeScore));
        series.getData().add(new XYChart.Data<>("Technical", data.technicalScore));
        series.getData().add(new XYChart.Data<>("Analytical", data.analyticalSkill));

        chart.getData().add(series);

        Button btn = new Button("Back");
        btn.setOnAction(e -> Main.showDashboardScreen());

        view.getChildren().addAll(
                title,
                regLbl,
                aptLbl,
                techLbl,
                anlLbl,
                totalLbl,
                perfLbl,
                weakLbl,
                strongLbl,
                confLbl,
                chart,
                btn);
    }

    public VBox getView() {
        return view;
    }
}
