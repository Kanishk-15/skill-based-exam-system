package com.exam;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.*;

import java.io.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class ExamScreen {
    private BorderPane view;
    private List<Question> questions;
    private int currIdx = 0;
    private Map<Integer, String> selAnswers = new HashMap<>();

    private Label quesLbl, timerLbl, qNumLbl, diffLbl;
    private RadioButton optA, optB, optC, optD;
    private ToggleGroup toggleGrp;
    private Button prevBtn, nextBtn, submitBtn;

    private int timeLeft = 600;
    private Timeline timeline;
    private boolean submitted = false;
    private Process proctorProc;

    public ExamScreen() {

        launchProctorListener();

        view = new BorderPane();
        view.setPadding(new Insets(20));
        view.setCenter(new Label("Loading questions..."));

        CompletableFuture.runAsync(() -> {
            try {
                questions = ApiService.getQuestions();

                Platform.runLater(() -> {
                    if (questions != null && !questions.isEmpty()) {

                        setupUI();
                        loadQuestion();

                        startProctoring();

                        startTimer();

                    } else {
                        view.setCenter(new Label("No questions available."));
                    }
                });

            } catch (Exception e) {
                Platform.runLater(() -> view.setCenter(new Label("Failed to load questions from server.")));
            }
        });
    }

    private void launchProctorListener() {
        try {
            if (proctorProc != null && proctorProc.isAlive()) {
                return;
            }

            ProcessBuilder pb = new ProcessBuilder("python", "D:\\JavaProject\\JavaProject_DL.py");
            pb.directory(new File("D:\\JavaProject"));
            pb.redirectErrorStream(true);

            proctorProc = pb.start();

            System.out.println("Python proctor listener started");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startProctoring() {
        String regNo = UserSession.getLoggedInRegNo();

        try {
            File startFile = new File("D:\\JavaProject\\start_proctor.txt");
            File stopFile = new File("D:\\JavaProject\\stop_proctor.txt");

            if (stopFile.exists()) {
                stopFile.delete();
            }
            if (startFile.exists()) {
                startFile.delete();
            }

            FileWriter fw = new FileWriter(startFile);
            fw.write(regNo);
            fw.close();

            System.out.println("START FILE CREATED");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void stopProctoring() {
        try {
            File file = new File("D:\\JavaProject\\stop_proctor.txt");

            if (file.exists()) {
                file.delete();
            }

            FileWriter fw = new FileWriter(file);
            fw.write("stop");
            fw.close();

            System.out.println("STOP FILE CREATED");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setupUI() {
        // Timer
        timerLbl = new Label("Time Left: 10:00");
        timerLbl.setStyle("-fx-font-size: 16px; -fx-text-fill: red; -fx-font-weight: bold;");

        qNumLbl = new Label();
        HBox top = new HBox(50, qNumLbl, timerLbl);
        top.setAlignment(Pos.CENTER);
        view.setTop(top);

        VBox center = new VBox(15);
        center.setAlignment(Pos.CENTER_LEFT);

        diffLbl = new Label();
        diffLbl.setStyle("-fx-font-weight: bold; -fx-padding: 5; -fx-background-radius: 5;");

        // Question
        quesLbl = new Label();
        quesLbl.setStyle("-fx-font-size: 18px; -fx-wrap-text: true;");

        // Options
        toggleGrp = new ToggleGroup();
        optA = new RadioButton();
        optA.setToggleGroup(toggleGrp);
        optB = new RadioButton();
        optB.setToggleGroup(toggleGrp);
        optC = new RadioButton();
        optC.setToggleGroup(toggleGrp);
        optD = new RadioButton();
        optD.setToggleGroup(toggleGrp);

        toggleGrp.selectedToggleProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                RadioButton sel = (RadioButton) newV;
                selAnswers.put(questions.get(currIdx).getId(), sel.getText());
            }
        });

        center.getChildren().addAll(diffLbl, quesLbl, optA, optB, optC, optD);
        view.setCenter(center);

        prevBtn = new Button("Previous");
        nextBtn = new Button("Next");

        // Submit button
        submitBtn = new Button("Submit Exam");
        submitBtn.setStyle("-fx-background-color: red; -fx-text-fill: white;");

        prevBtn.setOnAction(e -> {
            currIdx--;
            loadQuestion();
        });

        nextBtn.setOnAction(e -> {
            currIdx++;
            loadQuestion();
        });

        submitBtn.setOnAction(e -> {
            if (!submitted) {
                submitted = true;
                stopProctoring();
                submitExam();
            }
        });

        HBox bottom = new HBox(15, prevBtn, nextBtn, submitBtn);
        bottom.setAlignment(Pos.CENTER);
        view.setBottom(bottom);
    }

    private void loadQuestion() {
        Question q = questions.get(currIdx);
        qNumLbl.setText("Question " + (currIdx + 1) + " / " + questions.size());
        quesLbl.setText(q.getText());

        String cat = q.getCategory() != null ? q.getCategory() : "General";
        diffLbl.setText("Category: " + cat);

        optA.setText(q.getOptionA());
        optB.setText(q.getOptionB());
        optC.setText(q.getOptionC());
        optD.setText(q.getOptionD());

        toggleGrp.selectToggle(null);
        String saved = selAnswers.get(q.getId());
        if (saved != null) {
            if (saved.equals(optA.getText()))
                toggleGrp.selectToggle(optA);
            else if (saved.equals(optB.getText()))
                toggleGrp.selectToggle(optB);
            else if (saved.equals(optC.getText()))
                toggleGrp.selectToggle(optC);
            else if (saved.equals(optD.getText()))
                toggleGrp.selectToggle(optD);
        }

        prevBtn.setDisable(currIdx == 0);
        nextBtn.setDisable(currIdx == questions.size() - 1);
    }

    private void startTimer() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            timeLeft--;
            int min = timeLeft / 60;
            int sec = timeLeft % 60;
            timerLbl.setText(String.format("Time Left: %02d:%02d", min, sec));

            if (timeLeft <= 0 && !submitted) {
                submitted = true;
                stopProctoring();
                submitExam();
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void submitExam() {
        if (timeline != null)
            timeline.stop();

        submitBtn.setDisable(true);
        submitBtn.setText("Submitting..Please wait");

        CompletableFuture.runAsync(() -> {
            try {
                ResultScreen.ResultData result = ApiService.submitExam(selAnswers);
                String regNo = UserSession.getLoggedInRegNo();

                ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c",
                        "python D:\\JavaProject\\JavaProject_ML.py " + regNo);

                pb.redirectErrorStream(true);
                Process process = pb.start();

                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("ML: " + line);
                }

                process.waitFor();

                ResultScreen.ResultData finalResult = ApiService.getResult(regNo);
                Platform.runLater(() -> Main.showResultScreen(finalResult));

            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    submitBtn.setDisable(false);
                    submitBtn.setText("Submit Exam");
                });
            }
        });
    }

    public BorderPane getView() {
        return view;
    }
}
