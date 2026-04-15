package com.exam.backend.controller;

import com.exam.backend.dto.LoginRequest;
import com.exam.backend.dto.ResultResponse;
import com.exam.backend.model.Admin;
import com.exam.backend.model.ExamResult;
import com.exam.backend.model.Question;
import com.exam.backend.model.User;
import com.exam.backend.repository.AdminRepository;
import com.exam.backend.repository.ExamResultRepository;
import com.exam.backend.repository.QuestionRepository;
import com.exam.backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
public class ExamController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private ExamResultRepository resultRepository;

    @Autowired
    private AdminRepository adminRepository;

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request) {
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        if (userOptional.isPresent() && userOptional.get().getPassword().equals(request.getPassword())) {
            return ResponseEntity.ok(userOptional.get().getRegNo());
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
    }

    @PostMapping("/admin/login")
    public ResponseEntity<String> adminLogin(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        Optional<Admin> adminOptional = adminRepository.findByUsername(username);
        if (adminOptional.isPresent() && adminOptional.get().getPassword().equals(password)) {
            return ResponseEntity.ok("Admin login successful");
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid admin credentials");
    }

    @GetMapping("/questions")
    public ResponseEntity<List<Question>> getQuestions() {
        return ResponseEntity.ok(questionRepository.findAll());
    }

    @PostMapping("/submit-exam")
    public ResponseEntity<ResultResponse> submitExam(
            @RequestParam String regNo,
            @RequestBody Map<Integer, String> studentAnswers) {

        int aptScore = 0;
        int techScore = 0;
        int anlScore = 0;

        List<Question> allQuestions = questionRepository.findAll();

        for (Question q : allQuestions) {
            String studentAnswer = studentAnswers.get(q.getId());
            if (studentAnswer != null && studentAnswer.trim().equalsIgnoreCase(q.getCorrectAnswer().trim())) {
                switch (q.getCategory().toLowerCase().trim()) {
                    case "aptitude":
                        aptScore++;
                        break;
                    case "technical":
                        techScore++;
                        break;
                    case "analytical":
                        anlScore++;
                        break;
                }
            }
        }

        int total = aptScore + techScore + anlScore;

        ExamResult dbResult = new ExamResult();
        dbResult.setRegNo(regNo);
        dbResult.setAptitudeScore(aptScore);
        dbResult.setTechnicalScore(techScore);
        dbResult.setAnalyticalSkill(anlScore);
        dbResult.setTotalScore(total);

        resultRepository.save(dbResult);

        ResultResponse response = new ResultResponse(regNo, aptScore, techScore, anlScore);
        response.setTotalScore(total);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/result")
    public ResponseEntity<ResultResponse> getResult(@RequestParam String regNo) {
        Optional<ExamResult> resultOpt = resultRepository.findTopByRegNoOrderByIdDesc(regNo);

        if (resultOpt.isPresent()) {
            ExamResult r = resultOpt.get();
            ResultResponse response = new ResultResponse(regNo, r.getAptitudeScore(), r.getTechnicalScore(),
                    r.getAnalyticalSkill());

            response.setTotalScore(r.getTotalScore());
            response.setPerformance(r.getPerformance());
            response.setWeakArea(r.getWeakArea() != null ? r.getWeakArea() : "Not Available");
            response.setStrongArea(r.getStrongArea() != null ? r.getStrongArea() : "Not Available");
            response.setConfidence(r.getConfidence());

            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @GetMapping("/results")
    public ResponseEntity<List<ExamResult>> getAllResults() {
        return ResponseEntity.ok(resultRepository.findAllByOrderByIdDesc());
    }

    @GetMapping("/cheating-logs")
    public ResponseEntity<List<Map<String, Object>>> getCheatingLogs() {
        List<Map<String, Object>> logs = new ArrayList<>();

        try {
            java.sql.Connection conn = java.sql.DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/online_exam_db", "root", "admin");
            String query = "SELECT * FROM cheating_log ORDER BY id DESC";
            java.sql.PreparedStatement ps = conn.prepareStatement(query);
            java.sql.ResultSet rs = ps.executeQuery();
            java.sql.ResultSetMetaData meta = rs.getMetaData();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", getColumnValue(rs, meta, "id"));
                row.put("regNo", getColumnValue(rs, meta, "reg_no", "regNo"));
                row.put("eventType", getColumnValue(rs, meta, "event_type", "eventType"));
                row.put("timestamp", getColumnValue(rs, meta,
                        "event_time", "log_time", "created_at", "timestamp", "cheat_time"));
                logs.add(row);
            }

            rs.close();
            ps.close();
            conn.close();
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    private Object getColumnValue(java.sql.ResultSet rs, java.sql.ResultSetMetaData meta, String... names)
            throws java.sql.SQLException {
        for (String name : names) {
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                String col = meta.getColumnLabel(i);
                if (col != null && col.equalsIgnoreCase(name)) {
                    Object value = rs.getObject(i);
                    return value != null ? value.toString() : null;
                }
            }
        }
        return null;
    }

    @PostMapping("/log-cheating")
    public ResponseEntity<String> logCheating(@RequestParam String regNo, @RequestParam String event) {
        try {
            java.sql.Connection conn = java.sql.DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/online_exam_db", "root", "admin");
            String query = "INSERT INTO cheating_log (reg_no, event_type) VALUES (?, ?)";
            java.sql.PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, regNo);
            ps.setString(2, event);
            ps.executeUpdate();
            ps.close();
            conn.close();
            return ResponseEntity.ok("Logged");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error");
        }
    }

    @GetMapping("/students")
    public ResponseEntity<List<User>> getAllStudents() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    @PostMapping("/students")
    public ResponseEntity<User> addStudent(@RequestBody User newUser) {
        if (newUser.getPassword() == null || newUser.getPassword().isEmpty()) {
            newUser.setPassword("1234");
        }
        return ResponseEntity.ok(userRepository.save(newUser));
    }

    @PutMapping("/students/{id}")
    public ResponseEntity<User> updateStudent(@PathVariable int id, @RequestBody User userDetails) {
        return userRepository.findById(id).map(user -> {
            user.setFullName(userDetails.getFullName());
            user.setEmail(userDetails.getEmail());
            user.setRegNo(userDetails.getRegNo());
            if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
                user.setPassword(userDetails.getPassword());
            }
            return ResponseEntity.ok(userRepository.save(user));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable int id) {
        userRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/questions")
    public ResponseEntity<Question> addQuestion(@RequestBody Question newQuestion) {
        return ResponseEntity.ok(questionRepository.save(newQuestion));
    }

    @PutMapping("/questions/{id}")
    public ResponseEntity<Question> updateQuestion(@PathVariable int id, @RequestBody Question updatedQuestion) {
        return questionRepository.findById(id).map(q -> {
            q.setText(updatedQuestion.getText());
            q.setOptionA(updatedQuestion.getOptionA());
            q.setOptionB(updatedQuestion.getOptionB());
            q.setOptionC(updatedQuestion.getOptionC());
            q.setOptionD(updatedQuestion.getOptionD());
            q.setCategory(updatedQuestion.getCategory());
            q.setCorrectAnswer(updatedQuestion.getCorrectAnswer());
            return ResponseEntity.ok(questionRepository.save(q));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/questions/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable int id) {
        if (questionRepository.existsById(id)) {
            questionRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
