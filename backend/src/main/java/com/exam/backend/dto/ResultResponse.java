package com.exam.backend.dto;

public class ResultResponse {

    private String regNo;
    private int aptitudeScore;
    private int technicalScore;
    private int analyticalSkill;

    private int totalScore;
    private String performance;
    private String weakArea;
    private String strongArea;
    private double confidence;

    public ResultResponse(String regNo, int aptitudeScore, int technicalScore, int analyticalSkill) {
        this.regNo = regNo;
        this.aptitudeScore = aptitudeScore;
        this.technicalScore = technicalScore;
        this.analyticalSkill = analyticalSkill;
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

    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    public void setAptitudeScore(int aptitudeScore) {
        this.aptitudeScore = aptitudeScore;
    }

    public void setTechnicalScore(int technicalScore) {
        this.technicalScore = technicalScore;
    }

    public void setAnalyticalSkill(int analyticalSkill) {
        this.analyticalSkill = analyticalSkill;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public void setPerformance(String performance) {
        this.performance = performance;
    }

    public void setWeakArea(String weakArea) {
        this.weakArea = weakArea;
    }

    public void setStrongArea(String strongArea) {
        this.strongArea = strongArea;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }
}