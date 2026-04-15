package com.exam.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "exam_results")
public class ExamResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reg_no")
    private String regNo;

    @Column(name = "aptitude_score")
    private int aptitudeScore;

    @Column(name = "technical_score")
    private int technicalScore;

    @Column(name = "analytical_skill")
    private int analyticalSkill;

    @Column(name = "total_score")
    private int totalScore;

    private String performance;

    @Column(name = "weak_area")
    private String weakArea;

    @Column(name = "strong_area")
    private String strongArea;

    private double confidence;

    public Long getId() {
        return id;
    }

    public String getRegNo() {
        return regNo;
    }

    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    public int getAptitudeScore() {
        return aptitudeScore;
    }

    public void setAptitudeScore(int aptitudeScore) {
        this.aptitudeScore = aptitudeScore;
    }

    public int getTechnicalScore() {
        return technicalScore;
    }

    public void setTechnicalScore(int technicalScore) {
        this.technicalScore = technicalScore;
    }

    public int getAnalyticalSkill() {
        return analyticalSkill;
    }

    public void setAnalyticalSkill(int analyticalSkill) {
        this.analyticalSkill = analyticalSkill;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public String getPerformance() {
        return performance;
    }

    public void setPerformance(String performance) {
        this.performance = performance;
    }

    public String getWeakArea() {
        return weakArea;
    }

    public void setWeakArea(String weakArea) {
        this.weakArea = weakArea;
    }

    public String getStrongArea() {
        return strongArea;
    }

    public void setStrongArea(String strongArea) {
        this.strongArea = strongArea;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }
}