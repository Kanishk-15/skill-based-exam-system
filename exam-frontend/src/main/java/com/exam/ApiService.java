package com.exam;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;

public class ApiService {

    private static final String BASE_URL = "http://localhost:8080";

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private static final Gson gson = new Gson();

    public static String login(String email, String password) throws Exception {
        Map<String, String> credentials = Map.of("email", email, "password", password);
        String json = gson.toJson(credentials);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            return response.body();
        }
        return null;
    }

    public static boolean adminLogin(String username, String password) throws Exception {
        Map<String, String> credentials = Map.of("username", username, "password", password);
        String json = gson.toJson(credentials);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/admin/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.statusCode() == 200;
    }

    public static ResultScreen.ResultData submitExam(Map<Integer, String> answers) throws Exception {
        String json = gson.toJson(answers);
        String regNo = UserSession.getLoggedInRegNo();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/submit-exam?regNo=" + regNo))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return gson.fromJson(response.body(), ResultScreen.ResultData.class);
    }

    public static ResultScreen.ResultData getResult(String regNo) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/result?regNo=" + regNo))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return gson.fromJson(response.body(), ResultScreen.ResultData.class);
    }

    public static List<ExamAttempt> getExamAttempts() throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/results")).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            Type listType = new TypeToken<List<ExamAttempt>>() {
            }.getType();
            return gson.fromJson(response.body(), listType);
        }
        return new ArrayList<>();
    }

    public static List<CheatingLogEntry> getCheatingLogs() throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/cheating-logs")).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            Type listType = new TypeToken<List<CheatingLogEntry>>() {
            }.getType();
            return gson.fromJson(response.body(), listType);
        }
        return new ArrayList<>();
    }

    public static void logCheating(String event) throws Exception {
        String regNo = UserSession.getLoggedInRegNo();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/log-cheating?regNo=" + regNo + "&event=" + event))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    public static List<Question> getQuestions() throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/questions")).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            Type listType = new TypeToken<List<Question>>() {
            }.getType();
            return gson.fromJson(response.body(), listType);
        }
        return new ArrayList<>();
    }

    public static boolean addQuestion(Question question) throws Exception {
        String json = gson.toJson(question);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/questions"))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode() == 200;
    }

    public static boolean updateQuestion(Question question) throws Exception {
        String json = gson.toJson(question);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/questions/" + question.getId()))
                .header("Content-Type", "application/json").PUT(HttpRequest.BodyPublishers.ofString(json)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode() == 200;
    }

    public static boolean deleteQuestion(int id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/questions/" + id)).DELETE().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode() == 200;
    }

    public static List<Student> getAllStudents() throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/students")).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            Type listType = new TypeToken<List<Student>>() {
            }.getType();
            return gson.fromJson(response.body(), listType);
        }
        return new ArrayList<>();
    }

    public static boolean addStudent(Student student) throws Exception {
        String json = gson.toJson(student);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/students"))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode() == 200;
    }

    public static boolean updateStudent(Student student) throws Exception {
        String json = gson.toJson(student);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/students/" + student.getId()))
                .header("Content-Type", "application/json").PUT(HttpRequest.BodyPublishers.ofString(json)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode() == 200;
    }

    public static boolean deleteStudent(int id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + "/students/" + id)).DELETE().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode() == 200;
    }
}
