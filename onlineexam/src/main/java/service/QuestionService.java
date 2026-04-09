package com.sovan.onlineexam.service;

import com.sovan.onlineexam.entity.Exam;
import com.sovan.onlineexam.entity.Question;
import com.sovan.onlineexam.repository.ExamRepository;
import com.sovan.onlineexam.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final ExamRepository examRepository;

    public QuestionService(QuestionRepository questionRepository, ExamRepository examRepository) {
        this.questionRepository = questionRepository;
        this.examRepository = examRepository;
    }

    public void saveQuestion(Long examId, Question question) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        question.setExam(exam);
        questionRepository.save(question);
    }

    public long countQuestionsByExam(Long examId) {
        return questionRepository.countByExamId(examId);
    }

    // ← ADD THIS
    public List<Question> getQuestionsByExam(Long examId) {
        return questionRepository.findByExamId(examId);
    }
}