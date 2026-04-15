package com.exam.backend.repository;

import com.exam.backend.model.ExamResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamResultRepository extends JpaRepository<ExamResult, Long> {

    Optional<ExamResult> findByRegNo(String regNo);

    Optional<ExamResult> findTopByRegNoOrderByIdDesc(String regNo);

    List<ExamResult> findAllByOrderByIdDesc();
}
