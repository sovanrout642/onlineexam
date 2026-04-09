package com.sovan.onlineexam.repository;

import com.sovan.onlineexam.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamRepository extends JpaRepository<Exam, Long> {

}