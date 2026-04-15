package com.exam;

public class ExamAttempt {
    private long id;
    private String regNo;
    private int aptitudeScore;
    private int technicalScore;
    private int analyticalSkill;
    private int totalScore;
    private String performance;
    private String weakArea;
    private String strongArea;
    private double confidence;

    public long getId() {
        return id;
    }

    public String getRegNo() {
        return regNo;
    }

    public int getAptitudeScore() {
        return aptitudeScore;
    }

    public int getTechnicalScore() {
        return technicalScore;
    }

    public int getAnalyticalSkill() {
        return analyticalSkill;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public String getPerformance() {
        return performance;
    }

    public String getWeakArea() {
        return weakArea;
    }

    public String getStrongArea() {
        return strongArea;
    }

    public double getConfidence() {
        return confidence;
    }
}
