package com.exam;

import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.application.Platform;
import javafx.collections.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class AdminDashboard {

    private BorderPane view;
    private VBox contentAr;

    public AdminDashboard() {
        view = new BorderPane();

        // Admin menu
        VBox sideBar = new VBox(20);
        sideBar.setPadding(new Insets(20));
        sideBar.setStyle("-fx-background-color: grey;");

        Label menuLbl = new Label("Admin Menu");
        menuLbl.setFont(Font.font("Arial", 20));
        menuLbl.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        Button manageQuesBtn = new Button("Manage Questions");
        manageQuesBtn.setStyle("-fx-font-size: 14px;");

        Button manageStudBtn = new Button("Manage Students");
        manageStudBtn.setStyle("-fx-font-size: 14px;");

        Button viewAttBtn = new Button("View Attempts");
        viewAttBtn.setStyle("-fx-font-size: 14px;");

        Button viewLogBtn = new Button("Cheating Logs");
        viewLogBtn.setStyle("-fx-font-size: 14px;");

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: red; -fx-text-fill: white; -fx-font-size: 14px;");
        logoutBtn.setOnAction(e -> Main.showAdminLoginScreen());

        sideBar.getChildren().addAll(menuLbl, manageQuesBtn, manageStudBtn, viewAttBtn, viewLogBtn, logoutBtn);
        view.setLeft(sideBar);

        contentAr = new VBox(20);
        contentAr.setPadding(new Insets(30));
        view.setCenter(contentAr);

        showWelcomeScreen();

        manageQuesBtn.setOnAction(e -> showManageQuestions());

        manageStudBtn.setOnAction(e -> showManageStudents());

        viewAttBtn.setOnAction(e -> showExamAttempts());

        viewLogBtn.setOnAction(e -> showCheatingLogs());
    }

    private void showWelcomeScreen() {
        contentAr.getChildren().clear();
    }

    private void showManageQuestions() {
        contentAr.getChildren().clear();
        contentAr.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("Manage Examination Questions");
        title.setFont(Font.font("Arial", 24));
        title.setStyle("-fx-font-weight: bold;");

        // Questions table
        TableView<Question> table = new TableView<>();

        TableColumn<Question, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Question, String> textCol = new TableColumn<>("Question");
        textCol.setCellValueFactory(new PropertyValueFactory<>("text"));

        TableColumn<Question, String> optACol = new TableColumn<>("A");
        optACol.setCellValueFactory(new PropertyValueFactory<>("optionA"));

        TableColumn<Question, String> optBCol = new TableColumn<>("B");
        optBCol.setCellValueFactory(new PropertyValueFactory<>("optionB"));

        TableColumn<Question, String> optCCol = new TableColumn<>("C");
        optCCol.setCellValueFactory(new PropertyValueFactory<>("optionC"));

        TableColumn<Question, String> optDCol = new TableColumn<>("D");
        optDCol.setCellValueFactory(new PropertyValueFactory<>("optionD"));

        TableColumn<Question, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<Question, String> ansCol = new TableColumn<>("Answer");
        ansCol.setCellValueFactory(new PropertyValueFactory<>("correctAnswer"));

        table.getColumns().addAll(idCol, textCol, optACol, optBCol, optCCol, optDCol, catCol, ansCol);

        CompletableFuture.runAsync(() -> {
            try {
                List<Question> quesList = ApiService.getQuestions();
                Platform.runLater(() -> {
                    ObservableList<Question> obsData = FXCollections.observableArrayList(quesList);
                    table.setItems(obsData);
                });
            } catch (Exception e) {
                System.out.println("Error fetching questions: " + e.getMessage());
            }
        });

        HBox actionBx = new HBox(15);
        Button addBtn = new Button("Add New Question");
        Button editBtn = new Button("Edit Selected");
        Button deleteBtn = new Button("Delete Selected");

        addBtn.setStyle("-fx-background-color: limegreen; -fx-text-fill: white; -fx-font-weight: bold;");
        editBtn.setStyle("-fx-background-color: orange; -fx-text-fill: white; -fx-font-weight: bold;");
        deleteBtn.setStyle("-fx-background-color: red; -fx-text-fill: white; -fx-font-weight: bold;");

        addBtn.setOnAction(e -> showAddDialog(table));

        deleteBtn.setOnAction(e -> {
            Question sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showAlert("No Selection", "Please select a question to delete.");
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Are you sure you want to delete question ID: " + sel.getId() + "?", ButtonType.YES,
                    ButtonType.NO);
            confirm.showAndWait();

            if (confirm.getResult() == ButtonType.YES) {
                CompletableFuture.runAsync(() -> {
                    try {
                        boolean success = ApiService.deleteQuestion(sel.getId());
                        if (success) {
                            Platform.runLater(() -> {
                                table.getItems().remove(sel);
                                System.out.println("Deleted Successfully!");
                            });
                        }
                    } catch (Exception ex) {
                        System.out.println("Failed to delete: " + ex.getMessage());
                    }
                });
            }
        });

        editBtn.setOnAction(e -> {
            Question sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showAlert("No Selection", "Please select a question to edit.");
                return;
            }
            showEditDialog(sel, table);
        });

        actionBx.getChildren().addAll(addBtn, editBtn, deleteBtn);

        contentAr.getChildren().addAll(title, table, actionBx);
    }

    public BorderPane getView() {
        return view;
    }

    private void showEditDialog(Question q, TableView<Question> table) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Question");
        dialog.setHeaderText("Editing Question ID: " + q.getId());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField textField = new TextField(q.getText());
        TextField optAField = new TextField(q.getOptionA());
        TextField optBField = new TextField(q.getOptionB());
        TextField optCField = new TextField(q.getOptionC());
        TextField optDField = new TextField(q.getOptionD());
        TextField ansField = new TextField(q.getCorrectAnswer());

        ComboBox<String> catBox = new ComboBox<>();
        catBox.getItems().addAll("Aptitude", "Technical", "Analytical");
        catBox.setValue(q.getCategory());

        grid.add(new Label("Question Text:"), 0, 0);
        grid.add(textField, 1, 0);
        grid.add(new Label("Option A:"), 0, 1);
        grid.add(optAField, 1, 1);
        grid.add(new Label("Option B:"), 0, 2);
        grid.add(optBField, 1, 2);
        grid.add(new Label("Option C:"), 0, 3);
        grid.add(optCField, 1, 3);
        grid.add(new Label("Option D:"), 0, 4);
        grid.add(optDField, 1, 4);
        grid.add(new Label("Category:"), 0, 5);
        grid.add(catBox, 1, 5);
        grid.add(new Label("Answer:"), 0, 6);
        grid.add(ansField, 1, 6);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                q.setText(textField.getText());
                q.setOptionA(optAField.getText());
                q.setOptionB(optBField.getText());
                q.setOptionC(optCField.getText());
                q.setOptionD(optDField.getText());
                q.setCategory(catBox.getValue());
                q.setCorrectAnswer(ansField.getText());

                CompletableFuture.runAsync(() -> {
                    try {
                        boolean success = ApiService.updateQuestion(q);
                        if (success) {
                            Platform.runLater(() -> table.refresh());
                        }
                    } catch (Exception ex) {
                        System.out.println("Update failed: " + ex.getMessage());
                    }
                });
            }
        });
    }

    private void showAddDialog(TableView<Question> table) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add New Question");
        dialog.setHeaderText("Enter details for the new question");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField textField = new TextField();
        textField.setPromptText("Enter question text...");
        TextField optAField = new TextField();
        TextField optBField = new TextField();
        TextField optCField = new TextField();
        TextField optDField = new TextField();
        TextField ansField = new TextField();

        ComboBox<String> catBox = new ComboBox<>();
        catBox.getItems().addAll("Aptitude", "Technical", "Analytical");
        catBox.setValue("Aptitude");

        grid.add(new Label("Question Text:"), 0, 0);
        grid.add(textField, 1, 0);
        grid.add(new Label("Option A:"), 0, 1);
        grid.add(optAField, 1, 1);
        grid.add(new Label("Option B:"), 0, 2);
        grid.add(optBField, 1, 2);
        grid.add(new Label("Option C:"), 0, 3);
        grid.add(optCField, 1, 3);
        grid.add(new Label("Option D:"), 0, 4);
        grid.add(optDField, 1, 4);
        grid.add(new Label("Category:"), 0, 5);
        grid.add(catBox, 1, 5);
        grid.add(new Label("Answer:"), 0, 6);
        grid.add(ansField, 1, 6);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (textField.getText().trim().isEmpty()) {
                    showAlert("Error", "Question text cannot be empty.");
                    return;
                }

                Question newQ = new Question();
                newQ.setText(textField.getText());
                newQ.setOptionA(optAField.getText());
                newQ.setOptionB(optBField.getText());
                newQ.setOptionC(optCField.getText());
                newQ.setOptionD(optDField.getText());
                newQ.setCategory(catBox.getValue());
                newQ.setCorrectAnswer(ansField.getText());

                CompletableFuture.runAsync(() -> {
                    try {
                        boolean success = ApiService.addQuestion(newQ);
                        if (success) {
                            Platform.runLater(() -> {
                                showManageQuestions();
                            });
                        }
                    } catch (Exception ex) {
                        System.out.println("Add failed: " + ex.getMessage());
                    }
                });
            }
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showExamAttempts() {
        contentAr.getChildren().clear();
        contentAr.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("Exam Attempts");
        title.setFont(Font.font("Arial", 24));
        title.setStyle("-fx-font-weight: bold;");

        // Results table
        TableView<ExamAttempt> table = new TableView<>();

        TableColumn<ExamAttempt, Long> idCol = new TableColumn<>("Attempt ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<ExamAttempt, String> regCol = new TableColumn<>("Reg No");
        regCol.setCellValueFactory(new PropertyValueFactory<>("regNo"));

        TableColumn<ExamAttempt, Integer> aptCol = new TableColumn<>("Aptitude");
        aptCol.setCellValueFactory(new PropertyValueFactory<>("aptitudeScore"));

        TableColumn<ExamAttempt, Integer> techCol = new TableColumn<>("Technical");
        techCol.setCellValueFactory(new PropertyValueFactory<>("technicalScore"));

        TableColumn<ExamAttempt, Integer> anlCol = new TableColumn<>("Analytical");
        anlCol.setCellValueFactory(new PropertyValueFactory<>("analyticalSkill"));

        TableColumn<ExamAttempt, Integer> totCol = new TableColumn<>("Total");
        totCol.setCellValueFactory(new PropertyValueFactory<>("totalScore"));

        TableColumn<ExamAttempt, String> perfCol = new TableColumn<>("Performance");
        perfCol.setCellValueFactory(new PropertyValueFactory<>("performance"));

        TableColumn<ExamAttempt, String> strongCol = new TableColumn<>("Strong Area");
        strongCol.setCellValueFactory(new PropertyValueFactory<>("strongArea"));

        TableColumn<ExamAttempt, String> weakCol = new TableColumn<>("Weak Area");
        weakCol.setCellValueFactory(new PropertyValueFactory<>("weakArea"));

        TableColumn<ExamAttempt, Double> confCol = new TableColumn<>("Confidence");
        confCol.setCellValueFactory(new PropertyValueFactory<>("confidence"));

        table.getColumns().addAll(idCol, regCol, aptCol, techCol, anlCol, totCol, perfCol, strongCol,
                weakCol, confCol);

        loadExamAttempts(table);

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> loadExamAttempts(table));

        contentAr.getChildren().addAll(title, table, refreshBtn);
    }

    private void loadExamAttempts(TableView<ExamAttempt> table) {
        CompletableFuture.runAsync(() -> {
            try {
                List<ExamAttempt> attempts = ApiService.getExamAttempts();
                Platform.runLater(() -> {
                    ObservableList<ExamAttempt> obsData = FXCollections.observableArrayList(attempts);
                    table.setItems(obsData);
                });
            } catch (Exception e) {
                System.out.println("Error fetching exam attempts: " + e.getMessage());
            }
        });
    }

    private void showCheatingLogs() {
        contentAr.getChildren().clear();
        contentAr.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("Cheating Logs");
        title.setFont(Font.font("Arial", 24));
        title.setStyle("-fx-font-weight: bold;");

        TableView<CheatingLogEntry> table = new TableView<>();

        TableColumn<CheatingLogEntry, Integer> idCol = new TableColumn<>("Log ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<CheatingLogEntry, String> regCol = new TableColumn<>("Reg No");
        regCol.setCellValueFactory(new PropertyValueFactory<>("regNo"));

        TableColumn<CheatingLogEntry, String> eventCol = new TableColumn<>("Event");
        eventCol.setCellValueFactory(new PropertyValueFactory<>("eventType"));

        TableColumn<CheatingLogEntry, String> timeCol = new TableColumn<>("Timestamp");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("timestamp"));

        table.getColumns().addAll(idCol, regCol, eventCol, timeCol);

        loadCheatingLogs(table);

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> loadCheatingLogs(table));

        contentAr.getChildren().addAll(title, table, refreshBtn);
    }

    private void loadCheatingLogs(TableView<CheatingLogEntry> table) {
        CompletableFuture.runAsync(() -> {
            try {
                List<CheatingLogEntry> logs = ApiService.getCheatingLogs();
                Platform.runLater(() -> {
                    ObservableList<CheatingLogEntry> obsData = FXCollections.observableArrayList(logs);
                    table.setItems(obsData);
                });
            } catch (Exception e) {
                System.out.println("Error fetching cheating logs: " + e.getMessage());
            }
        });
    }

    private void showManageStudents() {
        contentAr.getChildren().clear();
        contentAr.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("Manage Registered Students");
        title.setFont(Font.font("Arial", 24));
        title.setStyle("-fx-font-weight: bold;");

        // Students table
        TableView<Student> table = new TableView<>();

        TableColumn<Student, Integer> idCol = new TableColumn<>("User ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Student, String> nmCol = new TableColumn<>("Full Name");
        nmCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Student, String> mailCol = new TableColumn<>("Email Address");
        mailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Student, String> regCol = new TableColumn<>("Registration No.");
        regCol.setCellValueFactory(new PropertyValueFactory<>("regNo"));

        table.getColumns().addAll(idCol, nmCol, mailCol, regCol);

        CompletableFuture.runAsync(() -> {
            try {
                List<Student> studList = ApiService.getAllStudents();
                Platform.runLater(() -> {
                    ObservableList<Student> obsData = FXCollections.observableArrayList(studList);
                    table.setItems(obsData);
                });
            } catch (Exception e) {
                System.out.println("Error fetching students: " + e.getMessage());
            }
        });

        HBox actionBx = new HBox(15);
        Button addBtn = new Button("Add New Student");
        Button editBtn = new Button("Edit Selected");
        Button deleteBtn = new Button("Delete Selected");
        Button refreshBtn = new Button("Refresh");

        addBtn.setStyle("-fx-background-color: limegreen; -fx-text-fill: white; -fx-font-weight: bold;");
        editBtn.setStyle("-fx-background-color: orange; -fx-text-fill: white; -fx-font-weight: bold;");
        deleteBtn.setStyle("-fx-background-color: red; -fx-text-fill: white; -fx-font-weight: bold;");

        refreshBtn.setOnAction(e -> showManageStudents());
        addBtn.setOnAction(e -> showAddStudentDialog(table));

        editBtn.setOnAction(e -> {
            Student sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showAlert("No Selection", "Please select a student to edit.");
                return;
            }
            showEditStudentDialog(sel, table);
        });

        deleteBtn.setOnAction(e -> {
            Student sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showAlert("No Selection", "Please select a student to delete.");
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Are you sure you want to delete student: " + sel.getfullName() + "?", ButtonType.YES,
                    ButtonType.NO);
            confirm.showAndWait();

            if (confirm.getResult() == ButtonType.YES) {
                CompletableFuture.runAsync(() -> {
                    try {
                        boolean success = ApiService.deleteStudent(sel.getId());
                        if (success) {
                            Platform.runLater(() -> table.getItems().remove(sel));
                        }
                    } catch (Exception ex) {
                        System.out.println("Failed to delete student: " + ex.getMessage());
                    }
                });
            }
        });

        actionBx.getChildren().addAll(addBtn, editBtn, deleteBtn, refreshBtn);
        contentAr.getChildren().addAll(title, table, actionBx);
    }

    private void showAddStudentDialog(TableView<Student> table) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add New Student");
        dialog.setHeaderText("Enter details for the new student");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        TextField emailField = new TextField();
        emailField.setPromptText("Email Address");
        TextField regNoField = new TextField();
        regNoField.setPromptText("Registration No.");

        grid.add(new Label("Full Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Reg Number:"), 0, 2);
        grid.add(regNoField, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (nameField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty()) {
                    showAlert("Error", "Name and Email are required.");
                    return;
                }

                Student newStudent = new Student();
                newStudent.setfullName(nameField.getText());
                newStudent.setEmail(emailField.getText());
                newStudent.setRegNo(regNoField.getText());

                CompletableFuture.runAsync(() -> {
                    try {
                        boolean success = ApiService.addStudent(newStudent);
                        if (success) {
                            Platform.runLater(this::showManageStudents);
                        }
                    } catch (Exception e) {
                        System.out.println("Add student failed: " + e.getMessage());
                    }
                });
            }
        });
    }

    private void showEditStudentDialog(Student s, TableView<Student> table) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Student");
        dialog.setHeaderText("Editing Student: " + s.getfullName());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField(s.getfullName());
        TextField emailField = new TextField(s.getEmail());
        TextField regNoField = new TextField(s.getRegNo());

        grid.add(new Label("Full Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Reg Number:"), 0, 2);
        grid.add(regNoField, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                s.setfullName(nameField.getText());
                s.setEmail(emailField.getText());
                s.setRegNo(regNoField.getText());

                CompletableFuture.runAsync(() -> {
                    try {
                        boolean success = ApiService.updateStudent(s);
                        if (success) {
                            Platform.runLater(() -> table.refresh());
                        }
                    } catch (Exception ex) {
                        System.out.println("Update student failed: " + ex.getMessage());
                    }
                });
            }
        });
    }
}
