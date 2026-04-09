package com.sovan.onlineexam.repository;

import com.sovan.onlineexam.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    long countByExamId(Long examId); // existing method

    // Add this to fetch questions by exam
    List<Question> findByExamId(Long examId);
}